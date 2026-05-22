import { useEffect, useState, useRef } from "react";
import { Link, useParams } from "react-router-dom";
import toast from "react-hot-toast";
import { http, unwrap } from "../api/client";
import { getWsChatsUrl } from "../api/ws";
import { useAuth } from "../auth/AuthContext";
import Spinner from "../components/Spinner";

export default function ChatPage() {
  const { id } = useParams();
  const { access, user } = useAuth();
  const [messages, setMessages] = useState([]);
  const [text, setText] = useState("");
  const [loading, setLoading] = useState(true);
  const [sending, setSending] = useState(false);
  const bottom = useRef(null);
  const meId = user?.id != null ? String(user.id) : null;

  const appendMessage = (message) => {
    if (!message?.id) return;
    setMessages((current) => {
      if (current.some((item) => item.id === message.id)) {
        return current;
      }
      return [...current, message];
    });
  };

  const load = async () => {
    try {
      const m = await unwrap(http.get(`/api/chats/${id}/messages`));
      setMessages(m || []);
    } catch (e) {
      toast.error(e.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    setLoading(true);
    load();
  }, [id]);

  useEffect(() => {
    if (!id || !access) return undefined;
    const q = new URLSearchParams({ chatId: id, access_token: access || "" });
    const u = getWsChatsUrl(q.toString());
    const ws = new WebSocket(u);
    ws.onmessage = (ev) => {
      try {
        const p = JSON.parse(ev.data);
        if (p.type === "NEW_MESSAGE" && p.payload) {
          appendMessage(p.payload);
        }
        if (p.type === "MESSAGE_BLOCKED") {
          toast.error("Сообщение заблокировано модерацией.");
        }
      } catch {
        // ignore
      }
    };
    return () => ws.close();
  }, [id, access]);

  useEffect(() => {
    bottom.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages.length]);

  const send = async (e) => {
    e.preventDefault();
    if (!text.trim() || sending) return;
    setSending(true);
    try {
      const m = await unwrap(http.post(`/api/chats/${id}/messages`, { text }));
      setText("");
      appendMessage(m);
    } catch (x) {
      if (x.code === "MESSAGE_BLOCKED") {
        toast.error("Сообщение не отправлено: высокая вероятность токсичности. Переформулируйте.", {
          duration: 5000,
        });
      } else {
        toast.error(x.message || "Ошибка отправки");
      }
    } finally {
      setSending(false);
    }
  };

  if (loading) {
    return (
      <div className="page">
        <Spinner label="История…" />
      </div>
    );
  }

  return (
    <div className="page chat-page">
      <div className="chat-toolbar">
        <Link to="/chats" className="chat-back">
          ←
        </Link>
        <span className="chat-toolbar__title">Чат</span>
      </div>
      <div className="chat-bubbles" role="log">
        {messages.map((m) => {
          const mine = meId && m.senderId && String(m.senderId) === meId;
          return (
            <div key={m.id} className={`chat-bubble-wrap ${mine ? "chat-bubble-wrap--me" : ""}`}>
              <div className={`chat-bubble ${mine ? "chat-bubble--me" : ""}`}>
                {m.text}
                {m.toxicityScore != null && (
                  <span className="chat-bubble__score" title="оценка ML">
                    {" "}
                    · {(m.toxicityScore * 100).toFixed(0)}%
                  </span>
                )}
              </div>
            </div>
          );
        })}
        <div ref={bottom} />
      </div>
      <form className="chat-inputbar" onSubmit={send}>
        <input
          value={text}
          onChange={(e) => setText(e.target.value)}
          placeholder="Написать сообщение…"
          className="chat-inputbar__field"
          maxLength={4000}
          autoComplete="off"
        />
        <button type="submit" className="btn btn-primary chat-inputbar__send" disabled={sending || !text.trim()}>
          {sending ? "…" : "→"}
        </button>
      </form>
    </div>
  );
}
