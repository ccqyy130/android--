const router = require('express').Router();
const db = require('../db');
const auth = require('../middleware/auth');
const { ok, fail } = require('../utils/response');

function mapEvent(r) {
  return {
    id: r.id, title: r.title, description: r.description,
    location: r.location, startTime: r.start_time,
    participants: r.participants, coverUrl: r.cover_url
  };
}

router.get('/', async (req, res) => {
  const { page = 1, size = 20 } = req.query;
  const [rows] = await db.query(
    'SELECT * FROM fan_events ORDER BY start_time ASC LIMIT ? OFFSET ?',
    [Number(size), (Number(page)-1)*Number(size)]
  );
  ok(res, rows.map(mapEvent));
});

router.get('/:id', async (req, res) => {
  const [rows] = await db.query('SELECT * FROM fan_events WHERE id=?', [req.params.id]);
  if (!rows[0]) return fail(res, '活动不存在', 404);
  ok(res, mapEvent(rows[0]));
});

router.post('/:id/join', auth, async (req, res) => {
  const eventId = req.params.id;
  const [exists] = await db.query('SELECT 1 FROM fan_event_joins WHERE event_id=? AND user_id=?', [eventId, req.user.id]);
  if (!exists[0]) {
    await db.query('INSERT IGNORE INTO fan_event_joins(event_id,user_id) VALUES(?,?)', [eventId, req.user.id]);
    await db.query('UPDATE fan_events SET participants=participants+1 WHERE id=?', [eventId]);
  }
  ok(res, null);
});

module.exports = router;
