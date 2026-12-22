// node --test supabase/functions/posters/posters.test.ts
import assert from "node:assert/strict";
import { test } from "node:test";
import { handle } from "./posters.ts";

const config = { tmdbToken: "tmdb", twitchId: "id", twitchSecret: "secret" };
const post = (body: unknown) =>
  new Request("https://x/posters", { method: "POST", body: typeof body === "string" ? body : JSON.stringify(body) });

function fake(overrides: Record<string, () => Response> = {}) {
  const calls: { url: string; body: string }[] = [];
  const request = (async (url: string, init?: RequestInit) => {
    calls.push({ url, body: String(init?.body ?? "") });
    for (const part in overrides) if (url.includes(part)) return overrides[part]();
    if (url.includes("twitch")) return Response.json({ access_token: "t", expires_in: 0 });
    if (url.includes("igdb")) {
      return Response.json([{ slug: "arkham", summary: "Jogo", total_rating: 91, cover: { image_id: "co1" } }]);
    }
    return Response.json({ poster_path: "/p.jpg", vote_average: 7.2, vote_count: 10, overview: "Filme" });
  }) as typeof fetch;
  return { request, calls };
}

test("junta filmes, séries e jogos", async () => {
  const { request } = fake();
  const data = await (await handle(post({ films: ["268"], series: ["2287"], games: ["arkham"] }), config, request)).json();
  assert.deepEqual(data.films["268"], { poster: "https://image.tmdb.org/t/p/w342/p.jpg", rating: 7.2, synopsis: "Filme" });
  assert.equal(data.series["2287"].synopsis, "Filme");
  assert.equal(data.games.arkham.rating, 9.1);
});

test("descarta IDs fora do formato, sem injetar na consulta", async () => {
  const { request, calls } = fake();
  await handle(post({ films: ["1/../../account", 5], games: ['x"); limit 1; ('] }), config, request);
  assert.equal(calls.length, 0);
});

test("limita a quantidade por tipo", async () => {
  const { request, calls } = fake();
  await handle(post({ films: Array.from({ length: 500 }, (_, i) => String(i)) }), config, request);
  assert.equal(calls.length, 100);
});

test("queda do IGDB não derruba os filmes", async () => {
  const { request } = fake({ "api.igdb.com": () => new Response("", { status: 500 }) });
  const data = await (await handle(post({ films: ["268"], games: ["arkham"] }), config, request)).json();
  assert.ok(data.films["268"]);
  assert.deepEqual(data.games, {});
});

test("recusa GET e JSON inválido", async () => {
  assert.equal((await handle(new Request("https://x"), config)).status, 405);
  assert.equal((await handle(post("{"), config)).status, 400);
  assert.equal((await handle(post("null"), config)).status, 400);
});
