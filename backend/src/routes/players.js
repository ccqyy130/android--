const router = require('express').Router();
const db = require('../db');
const { ok, fail } = require('../utils/response');

router.get('/', async (req, res) => {
  const { teamId } = req.query;
  let sql = 'SELECT id,name,team_id AS teamId,team_name AS teamName,avatar_url AS avatarUrl,jersey_number AS jerseyNumber,project,total_points AS totalPoints FROM players';
  const params = [];
  if (teamId) { sql += ' WHERE team_id=?'; params.push(teamId); }
  const [rows] = await db.query(sql, params);
  ok(res, rows);
});

router.get('/:id', async (req, res) => {
  const [rows] = await db.query('SELECT id,name,team_id AS teamId,team_name AS teamName,avatar_url AS avatarUrl,jersey_number AS jerseyNumber,project,total_points AS totalPoints FROM players WHERE id=?', [req.params.id]);
  if (!rows[0]) return fail(res, '球员不存在', 404);
  ok(res, rows[0]);
});

module.exports = router;
