export const NEW_SAVE_SLOT = '__new_save__';

export interface GameSession {
  id: number;
  slotKey: string;
  sessionTitle: string | null;
  defaultTemplate: boolean;
  activeGame: boolean;
}
