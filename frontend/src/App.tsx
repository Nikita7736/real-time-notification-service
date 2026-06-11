import { useMemo, useState } from "react";
import { Client, IMessage } from "@stomp/stompjs";
import SockJS from "sockjs-client";

type NotificationMessage = {
  notificationId: string;
  userId: string;
  type: string;
  title: string;
  body: string;
  createdAt: string;
  metadata: Record<string, unknown>;
};

const BACKEND_URL = "http://localhost:8080/ws";
const API_BASE = "http://localhost:8080/api/v1";

function formatCreatedAt(raw: unknown): string {
  if (typeof raw === "string") {
    return raw;
  }
  if (raw != null && typeof raw === "object" && "epochSecond" in raw) {
    const o = raw as { epochSecond: number; nano?: number };
    const ms = o.epochSecond * 1000 + Math.floor((o.nano ?? 0) / 1_000_000);
    return new Date(ms).toISOString();
  }
  return JSON.stringify(raw);
}

async function readApiError(res: Response): Promise<string> {
  try {
    const text = await res.text();
    if (!text) {
      return res.statusText;
    }
    try {
      const j = JSON.parse(text) as { message?: string; cause?: string };
      return [j.message, j.cause].filter(Boolean).join(" — ") || text;
    } catch {
      return text;
    }
  } catch {
    return res.statusText;
  }
}

export default function App() {
  const [userId, setUserId] = useState("user-123");
  const [connected, setConnected] = useState(false);
  const [notifications, setNotifications] = useState<NotificationMessage[]>([]);
  const [client, setClient] = useState<Client | null>(null);
  const [topicKey, setTopicKey] = useState("stock:AAPL");
  const [title, setTitle] = useState("Price Alert");
  const [body, setBody] = useState("AAPL crossed $250");
  const [statusHint, setStatusHint] = useState<string | null>(null);

  const canConnect = useMemo(() => userId.trim().length > 0, [userId]);

  const connect = () => {
    if (!canConnect || client?.active) {
      return;
    }

    const stompClient = new Client({
      webSocketFactory: () => new SockJS(BACKEND_URL),
      connectHeaders: {
        userId
      },
      reconnectDelay: 3000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        setConnected(true);
        setStatusHint(null);
        stompClient.subscribe("/user/queue/notifications", (message: IMessage) => {
          try {
            const raw = JSON.parse(message.body) as Record<string, unknown>;
            const parsed: NotificationMessage = {
              notificationId: String(raw.notificationId ?? ""),
              userId: String(raw.userId ?? ""),
              type: String(raw.type ?? ""),
              title: String(raw.title ?? ""),
              body: String(raw.body ?? ""),
              createdAt: formatCreatedAt(raw.createdAt),
              metadata: (raw.metadata as Record<string, unknown>) ?? {}
            };
            setStatusHint(null);
            setNotifications((existing) => [parsed, ...existing].slice(0, 50));
          } catch (e) {
            setStatusHint(`Bad notification JSON: ${e instanceof Error ? e.message : String(e)}`);
          }
        });
      },
      onDisconnect: () => setConnected(false),
      onStompError: (frame) => {
        setConnected(false);
        setStatusHint(frame.headers["message"] || frame.body || "STOMP error");
      },
      onWebSocketClose: () => setConnected(false)
    });

    stompClient.activate();
    setClient(stompClient);
  };

  const disconnect = () => {
    client?.deactivate();
    setClient(null);
    setConnected(false);
  };

  const subscribeTopic = async () => {
    const res = await fetch(`${API_BASE}/subscriptions/subscribe`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId, topicKey })
    });
    if (!res.ok) {
      setStatusHint(`Subscribe failed (${res.status}): ${await readApiError(res)}`);
    } else {
      setStatusHint(null);
    }
  };

  const unsubscribeTopic = async () => {
    const res = await fetch(`${API_BASE}/subscriptions/unsubscribe`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId, topicKey })
    });
    if (!res.ok) {
      setStatusHint(`Unsubscribe failed (${res.status}): ${await readApiError(res)}`);
    } else {
      setStatusHint(null);
    }
  };

  const publishToUser = async () => {
    const res = await fetch(`${API_BASE}/notifications/publish`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        targetUserId: userId,
        topicKeys: [],
        notificationType: "USER_DIRECT",
        title,
        body,
        metadata: { source: "dashboard", severity: "info" }
      })
    });
    if (!res.ok) {
      setStatusHint(`Publish failed (${res.status}): ${await readApiError(res)}`);
    } else {
      setStatusHint("Publish accepted — waiting for Kafka → Redis → WebSocket…");
    }
  };

  const publishToTopic = async () => {
    const res = await fetch(`${API_BASE}/notifications/publish`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        targetUserId: null,
        topicKeys: [topicKey],
        notificationType: "TOPIC_BROADCAST",
        title,
        body,
        metadata: { source: "dashboard", topic: topicKey }
      })
    });
    if (!res.ok) {
      setStatusHint(`Publish failed (${res.status}): ${await readApiError(res)}`);
    } else {
      setStatusHint("Publish accepted — waiting for Kafka → Redis → WebSocket…");
    }
  };

  return (
    <main className="min-h-screen bg-slate-950 text-slate-50 p-6">
      <div className="max-w-3xl mx-auto">
        <h1 className="text-2xl font-bold mb-4">Realtime Notification Dashboard</h1>
        <div className="flex gap-2 mb-6">
          <input
            className="px-3 py-2 rounded bg-slate-900 border border-slate-700 w-full"
            value={userId}
            onChange={(e) => setUserId(e.target.value)}
            placeholder="Enter user id"
          />
          <button className="bg-emerald-600 px-4 py-2 rounded" onClick={connect} disabled={!canConnect || connected}>
            Connect
          </button>
          <button className="bg-rose-600 px-4 py-2 rounded" onClick={disconnect} disabled={!connected}>
            Disconnect
          </button>
        </div>
        <p className="mb-2">Status: {connected ? "Connected" : "Disconnected"}</p>
        {statusHint ? (
          <p className="mb-4 text-amber-300 text-sm whitespace-pre-wrap border border-amber-900/50 rounded p-2 bg-amber-950/30">
            {statusHint}
          </p>
        ) : (
          <p className="mb-4 text-slate-500 text-sm">
            Connect with the same user id you publish to; subscribe before topic broadcasts.
          </p>
        )}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-2 mb-6">
          <input
            className="px-3 py-2 rounded bg-slate-900 border border-slate-700"
            value={topicKey}
            onChange={(e) => setTopicKey(e.target.value)}
            placeholder="Topic key e.g. stock:AAPL"
          />
          <div className="flex gap-2">
            <button className="bg-indigo-600 px-4 py-2 rounded w-full" onClick={subscribeTopic}>
              Subscribe
            </button>
            <button className="bg-slate-700 px-4 py-2 rounded w-full" onClick={unsubscribeTopic}>
              Unsubscribe
            </button>
          </div>
          <input
            className="px-3 py-2 rounded bg-slate-900 border border-slate-700"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="Notification title"
          />
          <input
            className="px-3 py-2 rounded bg-slate-900 border border-slate-700"
            value={body}
            onChange={(e) => setBody(e.target.value)}
            placeholder="Notification body"
          />
          <button className="bg-cyan-700 px-4 py-2 rounded" onClick={publishToUser}>
            Publish To User
          </button>
          <button className="bg-purple-700 px-4 py-2 rounded" onClick={publishToTopic}>
            Publish To Topic
          </button>
        </div>
        <section className="space-y-3">
          {notifications.map((n) => (
            <article key={n.notificationId} className="bg-slate-900 border border-slate-700 rounded p-3">
              <div className="font-semibold">{n.title}</div>
              <div className="text-slate-300">{n.body}</div>
              <div className="text-xs text-slate-400 mt-2">{n.type} | {n.createdAt}</div>
            </article>
          ))}
        </section>
      </div>
    </main>
  );
}
