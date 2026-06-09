const router = require('express').Router();
const db = require('../db');
const { ok } = require('../utils/response');

router.get('/teams', async (req, res) => {
  const { project } = req.query;
  let sql = 'SELECT id,name AS name,logo_url AS logoUrl,points FROM teams';
  const params = [];
  if (project) { sql += ' WHERE id IN (SELECT DISTINCT home_team_id FROM matches WHERE project_name=?)'; params.push(project); }
  sql += ' ORDER BY points DESC';
  const [rows] = await db.query(sql, params);
  ok(res, rows.map((r, i) => ({ rank: i+1, id: r.id, name: r.name, logoUrl: r.logoUrl, points: r.points, change: 0 })));
});

router.get('/players', async (req, res) => {
  const { project } = req.query;
  let sql = 'SELECT id,name,avatar_url AS logoUrl,total_points AS points FROM players';
  const params = [];
  if (project) { sql += ' WHERE project=?'; params.push(project); }
  sql += ' ORDER BY total_points DESC';
  const [rows] = await db.query(sql, params);
  ok(res, rows.map((r, i) => ({ rank: i+1, id: r.id, name: r.name, logoUrl: r.logoUrl, points: r.points, change: 0 })));
});

module.exports = router;
