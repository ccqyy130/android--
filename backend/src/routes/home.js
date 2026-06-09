const router = require('express').Router();
const db = require('../db');
const { ok } = require('../utils/response');

router.get('/banners', async (req, res) => {
  const [rows] = await db.query('SELECT id, image_url AS imageUrl, link FROM banners');
  ok(res, rows);
});

router.get('/announcements', async (req, res) => {
  const [rows] = await db.query('SELECT id, title, content, created_at AS createdAt FROM announcements ORDER BY created_at DESC LIMIT 5');
  ok(res, rows);
});

module.exports = router;
