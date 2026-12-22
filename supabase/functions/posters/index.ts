// Entrada para Supabase Edge Functions.
import { handle } from "./posters.ts";

declare const Deno: { env: { get(name: string): string | undefined }; serve(h: (r: Request) => Promise<Response>): void };

function secret(name: string): string {
  const value = Deno.env.get(name);
  if (!value) throw new Error(`Falta o segredo ${name}`);
  return value;
}

const config = {
  tmdbToken: secret("TMDB_READ_TOKEN"),
  twitchId: secret("TWITCH_CLIENT_ID"),
  twitchSecret: secret("TWITCH_CLIENT_SECRET"),
};

Deno.serve((req) => handle(req, config));
