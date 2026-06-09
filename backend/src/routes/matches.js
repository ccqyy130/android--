const router = require('express').Router();
const db = require('../db');
const { ok, fail } = require('../utils/response');

function mapMatch(r) {
  return {
    id: r.id, homeTeamId: r.home_team_id, awayTeamId: r.away_team_id,
    homeTeamName: r.home_team_name, awayTeamName: r.away_team_name,
    homeTeamLogo: r.home_team_logo, awayTeamLogo: r.away_team_logo,
    venueId: r.venue_id, venueName: r.venue_name,
    startTime: r.start_time, status: r.status,
    homeScore: r.home_score, awayScore: r.away_score,
    groupName: r.group_name, projectName: r.project_name
  };
}

router.get('/', async (req, res) => {
  const { page = 1, size = 20, date, project, group, q } = req.query;
  let sql = 'SELECT * FROM matches WHERE 1=1';
  const params = [];
  if (date) { sql += ' AND DATE(FROM_UNIXTIME(start_time/1000))=?'; params.push(date); }
  if (project) { sql += ' AND project_name=?'; params.push(project); }
  if (group) { sql += ' AND group_name=?'; params.push(group); }
  if (q) { sql += ' AND (home_team_name LIKE ? OR away_team_name LIKE ?)'; params.push(`%${q}%`, `%${q}%`); }
  sql += ' ORDER BY start_time ASC LIMIT ? OFFSET ?';
  params.push(Number(size), (Number(page) - 1) * Number(size));
  const [rows] = await db.query(sql, params);
  ok(res, rows.map(mapMatch));
});

router.get('/:id', async (req, res) => {
  const [rows] = await db.query('SELECT * FROM matches WHERE id=?', [req.params.id]);
  if (!rows[0]) return fail(res, '比赛不存在', 404);
  ok(res, mapMatch(rows[0]));
});

router.get('/:id/seats', async (req, res) => {
  const [rows] = await db.query(
    'SELECT seat_no AS seatNo, is_sold AS isSold, price FROM match_seats WHERE match_id=?',
    [req.params.id]
  );
  ok(res, rows.map(r => ({ ...r, isSold: !!r.isSold })));
});

router.get('/:id/remaining', async (req, res) => {
  const [[{ cnt }]] = await db.query(
    'SELECT COUNT(*) AS cnt FROM match_seats WHERE match_id=? AND is_sold=0',
    [req.params.id]
  );
  ok(res, cnt);
});

module.exports = router;
