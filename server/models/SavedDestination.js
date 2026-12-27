const mongoose = require('mongoose');

const SavedDestinationSchema = new mongoose.Schema({
  userId: { type: String, required: true },
  destinationId: { type: String, required: true },
}, {
  timestamps: true,
});

SavedDestinationSchema.index({ userId: 1, destinationId: 1 }, { unique: true });

module.exports = mongoose.model('SavedDestination', SavedDestinationSchema);
