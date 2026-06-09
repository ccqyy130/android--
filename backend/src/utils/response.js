function ok(res, data) {
  res.json({ code: 0, message: 'success', data });
}
function fail(res, message, code = 400) {
  res.json({ code, message, data: null });
}
module.exports = { ok, fail };
