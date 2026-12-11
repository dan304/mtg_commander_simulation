export function cardArtUrl(path: string | null): string | null {
  return path ? `http://localhost:8082/api/card-art/${encodeURIComponent(path)}` : null;
}
