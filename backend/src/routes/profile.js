const router = require('express').Router();
const path = require('path');
const multer = require('multer');
const db = require('../db');
const auth = require('../middleware/auth');
const { ok, fail } = require('../utils/response');

const storage = multer.diskStorage({
  destination: path.join(__dirname, '../../uploads'),
  filename: (req, file, cb) => cb(null, `${Date.now()}-${file.originalname}`)
});
const upload = multer({ storage });

router.get('/', auth, async (req, res) => {
  const [rows] = await db.query(
    'SELECT id,nickname,phone,avatar_url AS avatarUrl,unit,points FROM users WHERE id=?',
    [req.user.id]
  );
  if (!rows[0]) return fail(res, '用户不存在', 404);
  ok(res, rows[0]);
});

router.put('/', auth, async (req, res) => {
  const { nickname, unit } = req.body;
  await db.query('UPDATE users SET nickname=?,unit=? WHERE id=?', [nickname, unit, req.user.id]);
  const [rows] = await db.query(
    'SELECT id,nickname,phone,avatar_url AS avatarUrl,unit,points FROM users WHERE id=?',
    [req.user.id]
  );
  ok(res, rows[0]);
});

router.post('/avatar', auth, upload.single('avatar'), async (req, res) => {
  if (!req.file) return fail(res, '未上传文件');
  const url = `/uploads/${req.file.filename}`;
  await db.query('UPDATE users SET avatar_url=? WHERE id=?', [url, req.user.id]);
  ok(res, url);
});

module.exports = router;
