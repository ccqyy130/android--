const router = require('express').Router();
const db = require('../db');
const { ok, fail } = require('../utils/response');

router.get('/', async (req, res) => {
  const [rows] = await db.query('SELECT id,name,logo_url AS logoUrl,group_name AS groupName,points,found_year AS foundYear FROM teams');
  ok(res, rows);
});

router.get('/:id', async (req, res) => {
  const [rows] = await db.query('SELECT id,name,logo_url AS logoUrl,group_name AS groupName,points,found_year AS foundYear FROM teams WHERE id=?', [req.params.id]);
  if (!rows[0]) return fail(res, '球队不存在', 404);
  ok(res, rows[0]);
});

module.exports = router;
