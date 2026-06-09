require('dotenv').config();
const express = require('express');
const cors = require('cors');
const http = require('http');
const path = require('path');
const { setupWebSocket } = require('./ws');

const app = express();
const server = http.createServer(app);

app.use(cors());
app.use(express.json());
app.use('/uploads', express.static(path.join(__dirname, '../uploads')));

app.use('/auth',        require('./routes/auth'));
app.use('/home',        require('./routes/home'));
app.use('/matches',     require('./routes/matches'));
app.use('/teams',       require('./routes/teams'));
app.use('/players',     require('./routes/players'));
app.use('/venues',      require('./routes/venues'));
app.use('/notifications', require('./routes/notifications'));
app.use('/rank',        require('./routes/rank'));
app.use('/posts',       require('./routes/posts'));
app.use('/predictions', require('./routes/predictions'));
app.use('/fan-events',  require('./routes/fanEvents'));
app.use('/orders',      require('./routes/orders'));
app.use('/profile',     require('./routes/profile'));
app.use('/admin',       require('./routes/admin'));

setupWebSocket(server);

const PORT = process.env.PORT || 3000;
server.listen(PORT, () => console.log(`Server running on http://localhost:${PORT}`));
