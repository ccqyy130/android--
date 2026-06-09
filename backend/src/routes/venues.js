const router = require('express').Router();
const db = require('../db');
const { ok } = require('../utils/response');

router.get('/', async (req, res) => {
  const [venues] = await db.query('SELECT id,name,address,lat,lng,capacity FROM venues');
  const [counts] = await db.query(
    `SELECT venue_id, COUNT(*) AS cnt FROM matches
     WHERE DATE(FROM_UNIXTIME(start_time/1000))=CURDATE()
     GROUP BY venue_id`
  );
  const countMap = Object.fromEntries(counts.map(r => [r.venue_id, r.cnt]));
  ok(res, venues.map(v => ({ ...v, todayMatchCount: countMap[v.id] || 0 })));
});

module.exports = router;
