const fs = require('fs');
const path = require('path');

// Create minimal valid 81x81 PNG files
// PNG file signature
const PNG_SIGNATURE = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);

function createChunk(type, data) {
    const length = Buffer.alloc(4);
    length.writeUInt32BE(data.length, 0);
    const typeBuffer = Buffer.from(type);
    const crc = crc32(Buffer.concat([typeBuffer, data]));
    const crcBuffer = Buffer.alloc(4);
    crcBuffer.writeUInt32BE(crc, 0);
    return Buffer.concat([length, typeBuffer, data, crcBuffer]);
}

function crc32(buf) {
    let crc = 0xFFFFFFFF;
    for (let i = 0; i < buf.length; i++) {
        crc ^= buf[i];
        for (let j = 0; j < 8; j++) {
            crc = (crc >>> 1) ^ (crc & 1 ? 0xEDB88320 : 0);
        }
    }
    return (crc ^ 0xFFFFFFFF) >>> 0;
}

function createPNG(width, height, r, g, b, alpha = 255) {
    const IHDR = Buffer.alloc(13);
    IHDR.writeUInt32BE(width, 0);
    IHDR.writeUInt32BE(height, 4);
    IHDR[8] = 8; // bit depth
    IHDR[9] = 6; // color type (RGBA)
    IHDR[10] = 0; // compression
    IHDR[11] = 0; // filter
    IHDR[12] = 0; // interlace

    const rawData = [];
    for (let y = 0; y < height; y++) {
        rawData.push(0); // filter none
        for (let x = 0; x < width; x++) {
            rawData.push(r, g, b, alpha);
        }
    }

    const zlib = require('zlib');
    const compressed = zlib.deflateSync(Buffer.from(rawData));

    const chunks = [
        PNG_SIGNATURE,
        createChunk('IHDR', IHDR),
        createChunk('IDAT', compressed),
        createChunk('IEND', Buffer.alloc(0))
    ];

    return Buffer.concat(chunks);
}

// Create icon PNGs
const iconsDir = path.join(__dirname, '../src/static/icons');
fs.mkdirSync(iconsDir, { recursive: true });

// Home icon (gray)
fs.writeFileSync(path.join(iconsDir, 'home.png'), createPNG(81, 81, 127, 140, 141));
// Home active (green)
fs.writeFileSync(path.join(iconsDir, 'home-active.png'), createPNG(81, 81, 18, 109, 39));

// Target icon (gray)
fs.writeFileSync(path.join(iconsDir, 'target.png'), createPNG(81, 81, 127, 140, 141));
// Target active (green)
fs.writeFileSync(path.join(iconsDir, 'target-active.png'), createPNG(81, 81, 18, 109, 39));

// Add circle icon (gray)
fs.writeFileSync(path.join(iconsDir, 'add-circle.png'), createPNG(81, 81, 127, 140, 141));
// Add circle active (green)
fs.writeFileSync(path.join(iconsDir, 'add-circle-active.png'), createPNG(81, 81, 18, 109, 39));

// Explore icon (gray)
fs.writeFileSync(path.join(iconsDir, 'explore.png'), createPNG(81, 81, 127, 140, 141));
// Explore active (green)
fs.writeFileSync(path.join(iconsDir, 'explore-active.png'), createPNG(81, 81, 18, 109, 39));

// Person icon (gray)
fs.writeFileSync(path.join(iconsDir, 'person.png'), createPNG(81, 81, 127, 140, 141));
// Person active (green)
fs.writeFileSync(path.join(iconsDir, 'person-active.png'), createPNG(81, 81, 18, 109, 39));

console.log('Icons generated successfully!');
