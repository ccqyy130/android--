const jwt = require('jsonwebtoken');

function auth(req, res, next) {
  const header = req.headers['authorization'];
  if (!header || !header.startsWith('Bearer ')) {
    return res.json({ code: 401, message: '未授权', data: null });
  }
  try {
    req.user = jwt.verify(header.slice(7), process.env.JWT_SECRET);
    next();
  } catch {
    res.json({ code: 401, message: 'Token无效或已过期', data: null });
  }
}

module.exports = auth;
