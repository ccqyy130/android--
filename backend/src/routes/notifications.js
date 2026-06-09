const router = require('express').Router();
const db = require('../db');
const auth = require('../middleware/auth');
const { ok } = require('../utils/response');

router.get('/', auth, async (req, res) => {
  const { page = 1, size = 20 } = req.query;
  const [rows] = await db.query(
    'SELECT id,title,content,is_read AS isRead,created_at AS createdAt,match_id AS matchId FROM notifications WHERE user_id=? ORDER BY created_at DESC LIMIT ? OFFSET ?',
    [req.user.id, Number(size), (Number(page)-1)*Number(size)]
  );
  ok(res, rows.map(r => ({ ...r, isRead: !!r.isRead })));
});

router.post('/read-all', auth, async (req, res) => {
  await db.query('UPDATE notifications SET is_read=1 WHERE user_id=?', [req.user.id]);
  ok(res, null);
});

module.exports = router;
