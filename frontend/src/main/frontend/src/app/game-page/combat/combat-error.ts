export function combatError(error: unknown, fallback: string): string {
  const body = (error as { error?: { message?: string; detail?: string } })?.error;
  return body?.detail ?? body?.message ?? (error instanceof Error ? error.message : fallback);
}
