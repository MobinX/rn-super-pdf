# rn-super-pdf

Advanced PDF viewer for React Native and Expo using PDFium with text selection, highlighting, and gesture support.

## Features

- 🚀 **High Performance** - Optimized for 1000+ page PDFs with smart caching
- 📱 **Native Gestures** - Pinch-to-zoom, pan, double-tap, smooth animations
- ✨ **Text Selection** - Drag to select text with visual feedback handlers
- 🎨 **Custom Highlights** - Overlay custom highlights on PDF content
- 🔧 **Programmatic Control** - Full API for zoom, page navigation, text extraction
- 📊 **Hybrid Rendering** - Mix React Native components between PDF pages
- 🎯 **PDF Coordinates** - Resolution-independent coordinate system (72 DPI)

## Installation

```bash
npm install rn-super-pdf
```

or

```bash
yarn add rn-super-pdf
```

or

```bash
bun add rn-super-pdf
```

## Platform Support

| Platform | Status |
|----------|--------|
| Android  | ✅ Supported (PDFium) |
| iOS      | 🚧 Coming soon (PDFKit) |
| Web      | 🚧 Planned |

## Basic Usage

```tsx
import React, { useRef } from 'react';
import { Document, Page, DocumentMethods } from 'rn-super-pdf';
import { ScrollView, Text } from 'react-native';

function PdfViewer() {
  const docRef = useRef<DocumentMethods>(null);

  return (
    <ScrollView>
      <Document
        ref={docRef}
        path="/path/to/document.pdf"
        isPathUrl={false}
        onDocumentLoaded={(pageCount) => {
          console.log('Loaded', pageCount, 'pages');
        }}
      >
        <Text>Page 1</Text>
        <Page index={0} />
        
        <Text>Page 2 with highlights</Text>
        <Page 
          index={1}
          overlayHighlightedText={[
            {
              startX: 100,
              startY: 200,
              endX: 300,
              endY: 250,
              text: 'Highlighted text',
              color: '#FFFF00'
            }
          ]}
        />
      </Document>
    </ScrollView>
  );
}
```

## API Reference

### Document Component

#### Props

| Prop | Type | Default | Description |
|------|------|---------|-------------|
| `path` | `string` | **required** | Path to PDF file |
| `isPathUrl` | `boolean` | `false` | Whether path is a URL |
| `zoomLevel` | `number` | `100` | Initial zoom percentage (100 = 100%) |
| `minZoom` | `number` | `50` | Minimum zoom percentage |
| `maxZoom` | `number` | `500` | Maximum zoom percentage |
| `dragBGColor` | `string` | `"#FFEB3B"` | Background color for text selection |
| `dragTextColor` | `string` | `"#000000"` | Text color during selection |
| `handlerColor` | `string` | `"#FFC107"` | Color of drag handle indicators |
| `onZoomChange` | `(zoom: number) => void` | - | Callback when zoom changes |
| `onPanChange` | `(x: number, y: number) => void` | - | Callback when user pans |
| `onUserDragStart` | `(startX, startY, endX, endY) => void` | - | Text selection started |
| `onUserDragEnd` | `(startX, startY, endX, endY, text, positions) => void` | - | Text selection ended |
| `onLinkClicked` | `(link: string) => void` | - | PDF link clicked |
| `onDocumentLoaded` | `(pageCount: number) => void` | - | Document loaded successfully |
| `onDocumentError` | `(error: string) => void` | - | Error loading document |

#### Methods (via ref)

```tsx
const docRef = useRef<DocumentMethods>(null);

// Get base64 image of a page
const image = await docRef.current?.getPageImage(pageIndex);

// Set zoom programmatically (percentage)
docRef.current?.setZoom(200); // 200%

// Get current zoom
const zoom = docRef.current?.getZoom();

// Get total page count
const count = docRef.current?.getPageCount();

// Get page dimensions (PDF coordinates)
const { width, height } = await docRef.current?.getPageDimensions(pageIndex);

// Extract text from page
const text = await docRef.current?.extractTextFromPage(pageIndex);

// Get text bounding boxes
const boxes = await docRef.current?.getTextBoundingBoxes(pageIndex);

// Search text in document
const results = await docRef.current?.searchText('query');

// Scroll to specific page
docRef.current?.scrollToPage(pageIndex);
```

### Page Component

#### Props

| Prop | Type | Default | Description |
|------|------|---------|-------------|
| `index` | `number` | **required** | Page index (0-based) |
| `overlayHighlightedText` | `HighlightData[]` | `[]` | Array of highlights to overlay |
| `style` | `StyleProp<ViewStyle>` | - | Style for page container |

#### HighlightData Type

```tsx
type HighlightData = {
  startX: number;      // PDF coordinate (points, 72 DPI)
  startY: number;      // PDF coordinate
  endX: number;        // PDF coordinate
  endY: number;        // PDF coordinate
  text: string;        // Highlighted text content
  color: string;       // Hex color (e.g., "#FFFF00")
};
```

## Advanced Usage

### Controlled Zoom with Buttons

```tsx
const [zoomLevel, setZoomLevel] = useState(100);

<View>
  <Button title="Zoom In" onPress={() => setZoomLevel(prev => Math.min(prev + 50, 500))} />
  <Button title="Zoom Out" onPress={() => setZoomLevel(prev => Math.max(prev - 50, 50))} />
  
  <Document
    path={pdfPath}
    zoomLevel={zoomLevel}
    onZoomChange={setZoomLevel} // Sync with gesture zoom
  />
</View>
```

### Text Selection Handling

```tsx
<Document
  path={pdfPath}
  onUserDragEnd={(startX, startY, endX, endY, selectedText, positions) => {
    console.log('Selected:', selectedText);
    
    // Save highlight
    setHighlights(prev => [...prev, {
      startX, startY, endX, endY,
      text: selectedText,
      color: '#FFFF00'
    }]);
  }}
>
  <Page index={0} overlayHighlightedText={highlights} />
</Document>
```

### Performance for Large PDFs

For documents with 1000+ pages, use React Native's `FlatList` or `ScrollView` with dynamic page loading:

```tsx
<ScrollView>
  <Document path={largePdfPath}>
    {/* Only render visible pages */}
    {visiblePageIndices.map(index => (
      <Page key={index} index={index} />
    ))}
  </Document>
</ScrollView>
```

The native layer automatically caches rendered pages (LRU cache with 20MB limit) for optimal memory usage.

## Example App

The included example app demonstrates all features with a built-in PDF picker:

```bash
cd example
bun install  # or npm install
bun run android  # or npm run android
```

**Features in Example:**
- 📁 PDF document picker on launch
- 🎨 All gesture interactions (pinch, pan, double-tap)
- ✨ Text selection with visual feedback
- 📊 Text extraction demonstration
- 🖼️ Base64 page export
- 🎯 Custom highlight overlays

## Architecture

- **Native Rendering**: PDFium (Android) renders PDF pages to bitmaps
- **Smart Caching**: LRU bitmap cache (configurable size) for smooth scrolling
- **Gesture Handling**: All gestures (pinch, pan, drag) handled natively for 60fps
- **Coordinate System**: PDF coordinates (72 DPI points) for resolution independence
- **Hybrid Views**: React Native children interspersed between native PDF pages

## Contributing

Contributions are welcome! Please read the [contribution guidelines](CONTRIBUTING.md) first.

## License

MIT

## Credits

- Uses [PdfiumAndroid](https://github.com/barteksc/PdfiumAndroid) by barteksc
- Built with [Expo Modules API](https://docs.expo.dev/modules/overview/)
