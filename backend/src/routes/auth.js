const router = require('express').Router();
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const { v4: uuid } = require('uuid');
const db = require('../db');
const { ok, fail } = require('../utils/response');

// 模拟短信验证码存储（生产环境用Redis）
const smsCodes = new Map();

router.post('/sms', async (req, res) => {
  const { phone } = req.query;
  if (!phone) return fail(res, '手机号不能为空');
  const code = Math.floor(100000 + Math.random() * 900000).toString();
  smsCodes.set(phone, { code, expires: Date.now() + 60000 });
  console.log(`[SMS] ${phone} -> ${code}`);
  ok(res, null);
});

router.post('/login', async (req, res) => {
  const { phone, code } = req.body;
  if (!phone || !code) return fail(res, '参数不完整');
  const stored = smsCodes.get(phone);
  if (!stored || stored.code !== code || Date.now() > stored.expires) {
    // 开发模式：接受 123456
    if (code !== '123456') return fail(res, '验证码错误或已过期');
  }
  smsCodes.delete(phone);
  const [rows] = await db.query('SELECT * FROM users WHERE phone=?', [phone]);
  let user = rows[0];
  if (!user) {
    const id = uuid();
    await db.query(
      'INSERT INTO users(id,phone,nickname,created_at) VALUES(?,?,?,?)',
      [id, phone, `用户${phone.slice(-4)}`, Date.now()]
    );
    user = { id, phone, nickname: `用户${phone.slice(-4)}` };
  }
  const token = jwt.sign({ id: user.id, phone: user.phone }, process.env.JWT_SECRET, { expiresIn: process.env.JWT_EXPIRES_IN });
  ok(res, { token });
});

router.post('/login/password', async (req, res) => {
  const { account, password } = req.body;
  if (!account || !password) return fail(res, '参数不完整');
  const [rows] = await db.query('SELECT * FROM users WHERE account=? OR phone=?', [account, account]);
  const user = rows[0];
  if (!user || !user.password) return fail(res, '账号不存在');
  const valid = await bcrypt.compare(password, user.password);
  if (!valid) return fail(res, '密码错误');
  const token = jwt.sign({ id: user.id, phone: user.phone }, process.env.JWT_SECRET, { expiresIn: process.env.JWT_EXPIRES_IN });
  ok(res, { token });
});

router.post('/register', async (req, res) => {
  const { phone, code, password, role } = req.body;
  if (!phone || !code || !password) return fail(res, '参数不完整');
  const stored = smsCodes.get(phone);
  if (!stored || stored.code !== code || Date.now() > stored.expires) {
    if (code !== '123456') return fail(res, '验证码错误或已过期');
  }
  smsCodes.delete(phone);
  const [exists] = await db.query('SELECT id FROM users WHERE phone=?', [phone]);
  if (exists[0]) return fail(res, '手机号已注册');
  const id = uuid();
  const hash = await bcrypt.hash(password, 10);
  await db.query(
    'INSERT INTO users(id,phone,password,nickname,role,created_at) VALUES(?,?,?,?,?,?)',
    [id, phone, hash, `用户${phone.slice(-4)}`, role || 'audience', Date.now()]
  );
  const token = jwt.sign({ id, phone }, process.env.JWT_SECRET, { expiresIn: process.env.JWT_EXPIRES_IN });
  ok(res, { token });
});

router.post('/refresh', async (req, res) => {
  const header = req.headers['authorization'];
  if (!header) return fail(res, '未授权', 401);
  try {
    const payload = jwt.verify(header.slice(7), process.env.JWT_SECRET, { ignoreExpiration: true });
    const token = jwt.sign({ id: payload.id, phone: payload.phone }, process.env.JWT_SECRET, { expiresIn: process.env.JWT_EXPIRES_IN });
    ok(res, token);
  } catch {
    fail(res, 'Token无效', 401);
  }
});

module.exports = router;
