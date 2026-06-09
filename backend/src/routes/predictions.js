const router = require('express').Router();
const { v4: uuid } = require('uuid');
const db = require('../db');
const auth = require('../middleware/auth');
const { ok, fail } = require('../utils/response');

router.get('/', auth, async (req, res) => {
  const [rows] = await db.query(
    'SELECT id,match_id AS matchId,user_id AS userId,home_score AS homeScore,away_score AS awayScore,is_correct AS isCorrect,points FROM predictions WHERE user_id=?',
    [req.user.id]
  );
  ok(res, rows.map(r => ({ ...r, isCorrect: !!r.isCorrect })));
});

router.post('/', auth, async (req, res) => {
  const { matchId, homeScore, awayScore } = req.body;
  if (!matchId) return fail(res, '参数不完整');
  const id = uuid();
  await db.query(
    'INSERT INTO predictions(id,match_id,user_id,home_score,away_score) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE home_score=?,away_score=?',
    [id, matchId, req.user.id, homeScore, awayScore, homeScore, awayScore]
  );
  ok(res, { id, matchId, userId: req.user.id, homeScore, awayScore, isCorrect: false, points: 0 });
});

module.exports = router;
