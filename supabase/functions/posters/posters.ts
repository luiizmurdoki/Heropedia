/**
 * Busca pôster, nota e sinopse no TMDB e no IGDB sem expor as chaves no app.
 * POST { films: ["268"], series: ["2287"], games: ["batman-arkham-asylum"] }
 */

export type Config = { tmdbToken: string; twitchId: string; twitchSecret: string };
type Art = { poster: string | null; rating: number | null; synopsis: string | null };
type Fetch = typeof fetch;

const MAX_PER_TYPE = 100;
const PARALLEL = 10;
const NUMERIC = /^\d{1,9}$/;
const SLUG = /^[a-z0-9-]{1,150}$/;

let igdbToken: { value: string; expiresAt: number } | null = null;

/** A função é pública, então só aceita IDs no formato esperado e em quantidade limitada. */
function ids(value: unknown, pattern: RegExp): string[] {
  if (!Array.isArray(value)) return [];
  const valid = value.filter((id): id is string => typeof id === "string" && pattern.test(id));
  return [...new Set(valid)].slice(0, MAX_PER_TYPE);
}

async function inBatches<T>(items: string[], load: (id: string) => Promise<T | null>): Promise<Record<string, T>> {
  const found: Record<string, T> = {};
  for (let i = 0; i < items.length; i += PARALLEL) {
    const batch = items.slice(i, i + PARALLEL);
    const results = await Promise.allSettled(batch.map(load));
    results.forEach((result, j) => {
      if (result.status === "fulfilled" && result.value) found[batch[j]] = result.value;
    });
  }
  return found;
}

async function tmdb(kind: "movie" | "tv", id: string, config: Config, request: Fetch): Promise<Art | null> {
  const response = await request(`https://api.themoviedb.org/3/${kind}/${id}?language=pt-BR`, {
    headers: { Authorization: `Bearer ${config.tmdbToken}` },
  });
  if (!response.ok) return null;
  const data = await response.json();
  return {
    poster: data.poster_path ? `https://image.tmdb.org/t/p/w342${data.poster_path}` : null,
    rating: data.vote_count > 0 ? data.vote_average : null,
    synopsis: data.overview || null,
  };
}

async function twitchToken(config: Config, request: Fetch): Promise<string> {
  if (igdbToken && igdbToken.expiresAt > Date.now()) return igdbToken.value;
  const response = await request("https://id.twitch.tv/oauth2/token", {
    method: "POST",
    body: new URLSearchParams({
      client_id: config.twitchId,
      client_secret: config.twitchSecret,
      grant_type: "client_credentials",
    }),
  });
  if (!response.ok) throw new Error(`Twitch respondeu ${response.status}`);
  const data = await response.json();
  igdbToken = { value: data.access_token, expiresAt: Date.now() + (data.expires_in - 60) * 1000 };
  return igdbToken.value;
}

async function games(slugs: string[], config: Config, request: Fetch): Promise<Record<string, Art>> {
  if (slugs.length === 0) return {};
  const response = await request("https://api.igdb.com/v4/games", {
    method: "POST",
    headers: { "Client-ID": config.twitchId, Authorization: `Bearer ${await twitchToken(config, request)}` },
    body: `fields slug,summary,total_rating,cover.image_id; where slug = (${slugs.map((s) => `"${s}"`).join(",")}); limit ${MAX_PER_TYPE};`,
  });
  if (!response.ok) throw new Error(`IGDB respondeu ${response.status}`);
  const found: Record<string, Art> = {};
  for (const game of await response.json()) {
    found[game.slug] = {
      poster: game.cover ? `https://images.igdb.com/igdb/image/upload/t_cover_big/${game.cover.image_id}.jpg` : null,
      // O IGDB usa 0 a 100; o app mostra 0 a 10, como o TMDB.
      rating: game.total_rating ? game.total_rating / 10 : null,
      synopsis: game.summary || null,
    };
  }
  return found;
}

export async function handle(req: Request, config: Config, request: Fetch = fetch): Promise<Response> {
  if (req.method !== "POST") return Response.json({ error: "Use POST" }, { status: 405 });
  let body: Record<string, unknown>;
  try {
    body = await req.json();
  } catch {
    return Response.json({ error: "JSON inválido" }, { status: 400 });
  }
  if (typeof body !== "object" || body === null) return Response.json({ error: "JSON inválido" }, { status: 400 });

  const [films, series, gamesFound] = await Promise.all([
    inBatches(ids(body.films, NUMERIC), (id) => tmdb("movie", id, config, request)),
    inBatches(ids(body.series, NUMERIC), (id) => tmdb("tv", id, config, request)),
    games(ids(body.games, SLUG), config, request).catch((error) => {
      console.error(error.message);
      return {};
    }),
  ]);
  return Response.json({ films, series, games: gamesFound });
}
