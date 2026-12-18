import { API_BASE_URL } from '../../environments/api';

export function cardArtUrl(path: string | null): string | null {
  return path ? `${API_BASE_URL}/card-art/${encodeURIComponent(path)}` : null;
}
