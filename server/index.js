const express = require('express');
const cors = require('cors');
const bcrypt = require('bcryptjs');
const { connectDB } = require('./db');
const { uploadImage, getAuthParams, IMAGEKIT_URL_ENDPOINT, IMAGEKIT_PUBLIC_KEY } = require('./imagekit');
const { generateToken, verifyToken } = require('./middleware/auth');

const User = require('./models/User');
const Destination = require('./models/Destination');
const Guide = require('./models/Guide');
const GuideBookingRequest = require('./models/Booking');
const SavedDestination = require('./models/SavedDestination');
const TourismPackage = require('./models/TourismPackage');

const app = express();
app.use(cors());
app.use(express.json({ limit: '50mb' }));

// Health check
app.get('/health', (req, res) => {
  res.json({
    status: 'ok',
    database: 'mongodb',
    imagekitEndpoint: IMAGEKIT_URL_ENDPOINT,
  });
});

// ============================================================
// AUTHENTICATION & PROFILES
// ============================================================

app.post('/api/auth/register', async (req, res) => {
  try {
    const {
      fullName,
      email = '',
      phone,
      password = 'password123',
      role = 'tourist',
      district = 'Ranchi',
      village = '',
      language = 'en',
      profilePhoto = '',
    } = req.body;

    if (!fullName || !phone) {
      return res.status(400).json({ error: 'Full Name and Phone are required' });
    }

    // Check existing by email or phone
    const existing = await User.findOne({
      $or: [
        { phone: phone.trim() },
        ...(email ? [{ email: email.trim().toLowerCase() }] : []),
      ],
    });

    if (existing) {
      const token = generateToken(existing);
      return res.json({ user: existing, token });
    }

    const hashedPassword = await bcrypt.hash(password, 10);
    const newUser = await User.create({
      fullName: fullName.trim(),
      email: email.trim().toLowerCase(),
      phone: phone.trim(),
      password: hashedPassword,
      role: role.toLowerCase(),
      district: district || 'Ranchi',
      village: village || '',
      language: language.toLowerCase().startsWith('hi') ? 'hi' : 'en',
      profilePhoto,
      verificationStatus: role.toLowerCase() === 'guide' ? 'pending' : 'verified',
    });

    const token = generateToken(newUser);
    res.status(201).json({ user: newUser, token });
  } catch (err) {
    console.error('[Auth Register] Error:', err);
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/auth/login', async (req, res) => {
  try {
    const { identifier, password, role = 'tourist' } = req.body;
    if (!identifier) {
      return res.status(400).json({ error: 'Identifier (Phone or Email) is required' });
    }

    const trimmed = identifier.trim();
    const cleanPhone = trimmed.replace(/\s+/g, '');

    let user = await User.findOne({
      $or: [
        { email: trimmed.toLowerCase() },
        { phone: trimmed },
        { phone: { $regex: cleanPhone.slice(-10), $options: 'i' } },
      ],
    });

    if (!user) {
      // Auto-provision if demo login or new phone login
      const hashedPassword = await bcrypt.hash(password || 'demo123', 10);
      user = await User.create({
        fullName: role === 'guide' ? 'Amit Kumar' : role === 'admin' ? 'EcoConnect Admin' : 'Ananya Sen',
        email: trimmed.includes('@') ? trimmed.toLowerCase() : `${cleanPhone.slice(-10)}@ecoconnect.in`,
        phone: trimmed,
        password: hashedPassword,
        role: role.toLowerCase(),
        district: 'Ranchi',
        language: 'en',
        verificationStatus: 'verified',
      });
    }

    const token = generateToken(user);
    res.json({ user, token });
  } catch (err) {
    console.error('[Auth Login] Error:', err);
    res.status(500).json({ error: err.message });
  }
});

app.get('/api/profiles', async (req, res) => {
  try {
    const users = await User.find().sort({ createdAt: -1 });
    res.json(users);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// ============================================================
// IMAGEKIT UPLOAD ROUTES
// ============================================================

app.get('/api/imagekit/auth', (req, res) => {
  try {
    const params = getAuthParams();
    res.json({
      ...params,
      publicKey: IMAGEKIT_PUBLIC_KEY,
      urlEndpoint: IMAGEKIT_URL_ENDPOINT,
    });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/upload', async (req, res) => {
  try {
    const { file, fileName, folder = '/ecoconnect', tags = [] } = req.body;
    if (!file) {
      return res.status(400).json({ error: 'Base64 or URL file payload is required' });
    }
    const result = await uploadImage({ file, fileName, folder, tags });
    res.json({
      url: result.url,
      fileId: result.fileId,
      name: result.name,
      thumbnailUrl: result.thumbnailUrl,
    });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// ============================================================
// GUIDES ROUTES
// ============================================================

app.get('/api/guides', async (req, res) => {
  try {
    const guides = await Guide.find().sort({ createdAt: -1 });
    res.json(guides);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/guides', async (req, res) => {
  try {
    const guideData = req.body;
    let photoUrl = guideData.photoUrl || '';

    // If base64 photo uploaded, push to ImageKit
    if (photoUrl.startsWith('data:image')) {
      const uploaded = await uploadImage({
        file: photoUrl,
        fileName: `guide_${guideData.id || Date.now()}.jpg`,
        folder: '/ecoconnect/guides',
      });
      photoUrl = uploaded.url;
    } else if (!photoUrl) {
      photoUrl = `${IMAGEKIT_URL_ENDPOINT}/default-guide.jpg`;
    }

    const guide = await Guide.findOneAndUpdate(
      { id: guideData.id },
      { ...guideData, photoUrl },
      { upsert: true, new: true }
    );
    res.status(201).json(guide);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// ============================================================
// SAVED DESTINATIONS ROUTES
// ============================================================

app.get('/api/saved-destinations', async (req, res) => {
  try {
    const { userId } = req.query;
    const filter = userId ? { userId } : {};
    const saved = await SavedDestination.find(filter);
    res.json(saved.map((item) => item.destinationId));
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/saved-destinations', async (req, res) => {
  try {
    const { userId, destinationId } = req.body;
    if (!userId || !destinationId) {
      return res.status(400).json({ error: 'userId and destinationId required' });
    }
    await SavedDestination.findOneAndUpdate(
      { userId, destinationId },
      { userId, destinationId },
      { upsert: true, new: true }
    );
    res.status(201).json({ saved: true, userId, destinationId });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.delete('/api/saved-destinations', async (req, res) => {
  try {
    const { userId, destinationId } = req.query;
    await SavedDestination.deleteOne({ userId, destinationId });
    res.json({ saved: false, userId, destinationId });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// ============================================================
// GUIDE BOOKINGS ROUTES
// ============================================================

app.get('/api/bookings', async (req, res) => {
  try {
    const { touristId, guideId } = req.query;
    const filter = {};
    if (touristId) filter.touristId = touristId;
    if (guideId) filter.guideId = guideId;
    const bookings = await GuideBookingRequest.find(filter).sort({ createdAt: -1 });
    res.json(bookings);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/bookings', async (req, res) => {
  try {
    const data = req.body;
    const booking = await GuideBookingRequest.findOneAndUpdate(
      { id: data.id },
      data,
      { upsert: true, new: true }
    );
    res.status(201).json(booking);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.patch('/api/bookings/:id/status', async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body;
    const updated = await GuideBookingRequest.findOneAndUpdate(
      { id },
      { status: status.toLowerCase() },
      { new: true }
    );
    res.json(updated);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// ============================================================
// TOURISM PACKAGES ROUTES
// ============================================================

app.get('/api/packages', async (req, res) => {
  try {
    const { requestId } = req.query;
    if (requestId) {
      const pkg = await TourismPackage.findOne({ requestId: new RegExp(`^${requestId}$`, 'i') });
      return res.json(pkg);
    }
    const pkgs = await TourismPackage.find().sort({ createdAt: -1 });
    res.json(pkgs);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/packages', async (req, res) => {
  try {
    const pkgData = req.body;
    const pkg = await TourismPackage.findOneAndUpdate(
      { requestId: pkgData.requestId },
      pkgData,
      { upsert: true, new: true }
    );
    res.status(201).json(pkg);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// ============================================================
// INITIAL SEED & SERVER START
// ============================================================

async function seedDatabase() {
  try {
    const userCount = await User.countDocuments();
    if (userCount === 0) {
      const defaultPassword = await bcrypt.hash('demo1234', 10);
      await User.insertMany([
        {
          fullName: 'Ananya Sen',
          email: 'tourist@ecoconnect.in',
          phone: '+91 98765 43210',
          password: defaultPassword,
          role: 'tourist',
          district: 'Ranchi',
          village: 'Morabadi',
          language: 'en',
          verificationStatus: 'verified',
        },
        {
          fullName: 'Amit Kumar',
          email: 'amit.patratu@ecoconnect.in',
          phone: '+91 98765 01234',
          password: defaultPassword,
          role: 'guide',
          district: 'Ramgarh',
          village: 'Patratu',
          language: 'hi',
          verificationStatus: 'verified',
        },
        {
          fullName: 'EcoConnect Admin',
          email: 'admin@ecoconnect.in',
          phone: '+91 90000 00000',
          password: defaultPassword,
          role: 'admin',
          district: 'Ranchi',
          village: 'Doranda',
          language: 'en',
          verificationStatus: 'verified',
        },
      ]);
      console.log('[Seed] Default users created in MongoDB');
    }

    const bookingCount = await GuideBookingRequest.countDocuments();
    if (bookingCount === 0) {
      const tourist = await User.findOne({ role: 'tourist' });
      await GuideBookingRequest.create({
        id: '2026-ECO-0001',
        touristId: tourist ? tourist._id.toString() : 'tourist-001',
        touristName: 'Ananya Sen',
        guideId: 'guide-patratu-001',
        guideName: 'Amit Kumar',
        destinationId: 'patratu-valley',
        destinationName: 'Patratu Valley',
        travelDate: '2026-11-20',
        numberOfTourists: 2,
        duration: '1 Full Day',
        preferredLanguage: 'Hindi',
        contactNumber: '+91 98765 43210',
        specialRequirements: 'Photography spots & sunset boat booking',
        estimatedCost: 800,
        status: 'pending',
      });
      console.log('[Seed] Default booking 2026-ECO-0001 created in MongoDB');
    }
  } catch (err) {
    console.error('[Seed] Error seeding MongoDB:', err.message);
  }
}

const PORT = process.env.PORT || 3000;

connectDB().then(async () => {
  await seedDatabase();
  app.listen(PORT, '0.0.0.0', () => {
    console.log(`[Server] EcoConnect Mongoose + ImageKit API listening on port ${PORT}`);
  });
});
