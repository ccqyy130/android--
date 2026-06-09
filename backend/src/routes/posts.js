const router = require('express').Router();
const { v4: uuid } = require('uuid');
const db = require('../db');
const auth = require('../middleware/auth');
const { ok, fail } = require('../utils/response');

function mapPost(r) {
  return {
    id: r.id, userId: r.user_id, userName: r.user_name, userAvatar: r.user_avatar,
    title: r.title, content: r.content, images: r.images || '',
    likes: r.likes, comments: r.comments, createdAt: r.created_at
  };
}

router.get('/', async (req, res) => {
  const { page = 1, size = 20 } = req.query;
  const [rows] = await db.query(
    'SELECT * FROM posts ORDER BY created_at DESC LIMIT ? OFFSET ?',
    [Number(size), (Number(page)-1)*Number(size)]
  );
  ok(res, rows.map(mapPost));
});

router.get('/:id', async (req, res) => {
  const [rows] = await db.query('SELECT * FROM posts WHERE id=?', [req.params.id]);
  if (!rows[0]) return fail(res, '帖子不存在', 404);
  ok(res, mapPost(rows[0]));
});

router.post('/', auth, async (req, res) => {
  const { title, content, images = '' } = req.body;
  if (!title || !content) return fail(res, '标题和内容不能为空');
  const [users] = await db.query('SELECT nickname,avatar_url FROM users WHERE id=?', [req.user.id]);
  const user = users[0] || {};
  const id = uuid();
  await db.query(
    'INSERT INTO posts(id,user_id,user_name,user_avatar,title,content,images,created_at) VALUES(?,?,?,?,?,?,?,?)',
    [id, req.user.id, user.nickname||'', user.avatar_url||'', title, content, images, Date.now()]
  );
  const [rows] = await db.query('SELECT * FROM posts WHERE id=?', [id]);
  ok(res, mapPost(rows[0]));
});

router.post('/:id/like', auth, async (req, res) => {
  const postId = req.params.id;
  const [exists] = await db.query('SELECT 1 FROM post_likes WHERE post_id=? AND user_id=?', [postId, req.user.id]);
  if (exists[0]) {
    await db.query('DELETE FROM post_likes WHERE post_id=? AND user_id=?', [postId, req.user.id]);
    await db.query('UPDATE posts SET likes=GREATEST(0,likes-1) WHERE id=?', [postId]);
  } else {
    await db.query('INSERT IGNORE INTO post_likes(post_id,user_id) VALUES(?,?)', [postId, req.user.id]);
    await db.query('UPDATE posts SET likes=likes+1 WHERE id=?', [postId]);
  }
  ok(res, null);
});

router.get('/:id/comments', async (req, res) => {
  const [rows] = await db.query(
    'SELECT id,post_id AS postId,user_id AS userId,user_name AS userName,user_avatar AS userAvatar,content,created_at AS createdAt FROM comments WHERE post_id=? ORDER BY created_at ASC',
    [req.params.id]
  );
  ok(res, rows);
});

router.post('/:id/comments', auth, async (req, res) => {
  const { content } = req.body;
  if (!content) return fail(res, '内容不能为空');
  const [users] = await db.query('SELECT nickname,avatar_url FROM users WHERE id=?', [req.user.id]);
  const user = users[0] || {};
  const id = uuid();
  await db.query(
    'INSERT INTO comments(id,post_id,user_id,user_name,user_avatar,content,created_at) VALUES(?,?,?,?,?,?,?)',
    [id, req.params.id, req.user.id, user.nickname||'', user.avatar_url||'', content, Date.now()]
  );
  await db.query('UPDATE posts SET comments=comments+1 WHERE id=?', [req.params.id]);
  ok(res, { id, postId: req.params.id, userId: req.user.id, userName: user.nickname||'', userAvatar: user.avatar_url||'', content, createdAt: Date.now() });
});

module.exports = router;
