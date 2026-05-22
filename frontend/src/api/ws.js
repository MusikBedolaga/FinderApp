/**
 * WebSocket к gateway (CORS/прокси). При VITE_API_BASE — origin оттуда, иначе текущий хост (Vite proxy).
 */
export function getWsChatsUrl(queryString) {
  const base = import.meta.env.VITE_API_BASE;
  if (base) {
    const u = new URL(base, window.location.origin);
    u.protocol = u.protocol === "https:" ? "wss:" : "ws:";
    return `${u.origin}/ws/chats?${queryString}`;
  }
  const proto = window.location.protocol === "https:" ? "wss" : "ws";
  return `${proto}://${window.location.host}/ws/chats?${queryString}`;
}
