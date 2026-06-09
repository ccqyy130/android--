const router = require('express').Router();
const db = require('../db');
const { broadcastScore } = require('../ws');
const { ok, fail } = require('../utils/response');

// 管理接口：更新比分并广播（无需鉴权，生产环境应加管理员鉴权）
router.post('/:id/score', async (req, res) => {
  const { homeScore, awayScore, status } = req.body;
  await db.query(
    'UPDATE matches SET home_score=?,away_score=?,status=? WHERE id=?',
    [homeScore, awayScore, status || 'ongoing', req.params.id]
  );
  broadcastScore(req.params.id, homeScore, awayScore, status || 'ongoing');
  ok(res, null);
});

module.exports = router;
