import { API_BASE_URL } from '../../../environments/api';

export function cardArtUrl(path: string | null): string | null {
  return path ? `${API_BASE_URL}/card-art/${encodeURIComponent(path)}` : null;
}

export function cardArtPreviewPosition(target: HTMLElement, preferredLeft?: number,
                                       cardCount = 1): { left: number; top: number } {
  const rect = target.getBoundingClientRect();
  const gaps = (cardCount - 1) * 8;
  const cardWidth = Math.max(0, Math.min(375, (window.innerWidth - 16 - gaps) / cardCount,
    (window.innerHeight - 16) * 5 / 7));
  const width = cardWidth * cardCount + gaps;
  const height = cardWidth * 7 / 5;
  const right = rect.right + 12;
  const left = rect.left - width - 12;
  const preferred = preferredLeft ?? (right + width <= window.innerWidth - 8 ? right : left);
  return {
    left: Math.max(8, Math.min(preferred, window.innerWidth - width - 8)),
    top: Math.max(8, Math.min(rect.top, window.innerHeight - height - 8))
  };
}
