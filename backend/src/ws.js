const { WebSocketServer } = require('ws');
const db = require('./db');

// matchId -> Set of WebSocket clients
const rooms = new Map();

function setupWebSocket(server) {
  const wss = new WebSocketServer({ server, path: '/ws/match' });

  wss.on('connection', (ws, req) => {
    const matchId = req.url.split('/').pop();
    if (!rooms.has(matchId)) rooms.set(matchId, new Set());
    rooms.get(matchId).add(ws);

    ws.on('close', () => {
      rooms.get(matchId)?.delete(ws);
    });
  });
}

// 广播比分更新（供管理接口调用）
function broadcastScore(matchId, homeScore, awayScore, status) {
  const clients = rooms.get(matchId);
  if (!clients) return;
  const msg = JSON.stringify({ homeScore, awayScore, status });
  for (const ws of clients) {
    if (ws.readyState === 1) ws.send(msg);
  }
}

module.exports = { setupWebSocket, broadcastScore };
