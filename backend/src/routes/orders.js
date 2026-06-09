const router = require('express').Router();
const { v4: uuid } = require('uuid');
const db = require('../db');
const auth = require('../middleware/auth');
const { ok, fail } = require('../utils/response');

router.get('/', auth, async (req, res) => {
  const [rows] = await db.query(
    'SELECT id,match_id AS matchId,seat_no AS seatNo,price,status,created_at AS createdAt,qr_code AS qrCode FROM ticket_orders WHERE user_id=? ORDER BY created_at DESC',
    [req.user.id]
  );
  ok(res, rows);
});

router.post('/', auth, async (req, res) => {
  const { matchId, seatNos, payMethod } = req.body;
  if (!matchId || !seatNos?.length) return fail(res, '参数不完整');

  // 检查座位是否已售
  const placeholders = seatNos.map(() => '?').join(',');
  const [seats] = await db.query(
    `SELECT seat_no, is_sold FROM match_seats WHERE match_id=? AND seat_no IN (${placeholders})`,
    [matchId, ...seatNos]
  );
  const sold = seats.filter(s => s.is_sold);
  if (sold.length) return fail(res, `座位 ${sold.map(s => s.seat_no).join(',')} 已售出`);

  const totalPrice = seats.reduce((sum, s) => sum + (s.price || 0), 0);
  const id = uuid();
  const now = Date.now();

  await db.query(
    'INSERT INTO ticket_orders(id,user_id,match_id,seat_no,price,status,created_at,qr_code) VALUES(?,?,?,?,?,?,?,?)',
    [id, req.user.id, matchId, seatNos.join(','), totalPrice, 'paid', now, id]
  );
  await db.query(
    `UPDATE match_seats SET is_sold=1 WHERE match_id=? AND seat_no IN (${placeholders})`,
    [matchId, ...seatNos]
  );

  ok(res, { id, matchId, seatNo: seatNos.join(','), price: totalPrice, status: 'paid', createdAt: now, qrCode: id });
});

module.exports = router;
