# Copilot Instructions for rn-super-pdf

## Project Overview

This is an Expo module for React Native that provides advanced PDF viewing capabilities using PDFium (Android). The module features text selection, custom highlighting, gesture support (pinch-zoom, pan), and hybrid rendering that allows mixing React Native components between PDF pages.

## Build, Test, and Lint Commands

```bash
# Build the TypeScript module
npm run build

# Run linting
npm run lint

# Run tests
npm test

# Clean build artifacts
npm run clean

# Prepare for publishing
npm run prepare
```

### Opening Native Projects

```bash
# Open iOS project in Xcode (future)
npm run open:ios

# Open Android project in Android Studio
npm run open:android
```

### Development Workflow

1. Make changes to TypeScript source in `src/`
2. Run `npm run build` to compile (required before testing)
3. Test in the example app at `example/`
4. Native changes (Kotlin) don't require JS rebuild

## Architecture

### Module Structure

The module uses **platform-specific file resolution** via Expo's module system:

- **TypeScript/React Layer** (`src/`):
  - `Document.tsx` - Main PDF document container component with ref methods
  - `Page.tsx` - Individual page component for rendering specific pages
  - `RnSuperPdf.types.ts` - Comprehensive TypeScript type definitions
  - `index.ts` - Public API exports

- **Android Native Layer** (`android/src/main/java/com/mobinx/rnsuperpdf/`):
  - `RnSuperPdfModule.kt` - Module definition using Expo Modules API
  - `RnSuperPdfDocumentView.kt` - Main document view with PDFium integration
  - `RnSuperPdfPageView.kt` - Individual page view for highlight overlays
  - Uses **PDFium library** (`com.github.barteksc:pdfium-android:1.9.0`)

- **iOS Native Layer** (`ios/`) - **Not yet implemented**
  - Future: Will use PDFKit for iOS

### Key Design Patterns

#### 1. Hybrid Rendering Model

The Document component allows React Native children to be interspersed between native PDF pages.

- Scrolling is managed by React Native (users wrap in ScrollView/FlatList)
- Each Page component is a measured native view
- Native handles PDF rendering, React handles composition

#### 2. Coordinate System

All positions use **PDF coordinates (points, 72 DPI)** for resolution independence.
- Native handles transformation between PDF space and screen space
- Consistent across devices and zoom levels

#### 3. Gesture Handling Architecture

**Native Side (Android):**
- Handles ALL touch gestures: pinch-to-zoom, pan, double-tap, long-press
- ScaleGestureDetector for pinch-to-zoom
- GestureDetector for pan, tap, long-press
- Smooth native animations for zoom and pan
- Emits events to React Native on state changes

**React Native Side:**
- Observes changes via callbacks (`onZoomChange`, `onPanChange`)
- Can control zoom via `zoomLevel` prop (percentage: 100 = 100%, 200 = 200%)
- Displays UI controls based on native gesture state

#### 4. Performance & Memory Management

**For 1000+ page PDFs:**
- **PDF loaded once** - `PdfDocument` kept in memory, pages rendered on-demand
- **LRU Bitmap Cache** - 20MB limit, automatically evicts oldest pages
- **On-demand rendering** - Pages rendered as they become visible
- **Cache invalidation** - Clear cache on zoom changes for quality
- **Bitmap recycling** - Proper cleanup to avoid memory leaks

#### 5. Event System

Native-to-JS events using Expo's EventDispatcher pattern.

#### 6. Ref-based Methods

Document component exposes methods via `useImperativeHandle`.

### Text Selection Flow

1. **Long press** on PDF initiates selection
2. **Drag** to expand selection area
3. **Native extracts text** within selection bounds using PDFium
4. **Drag handlers** (yellow circles) shown at start/end points
5. **onUserDragStart** event fires with coordinates
6. **onUserDragEnd** event fires with coordinates + extracted text + bounding boxes
7. **React Native** can save selection as highlight
8. **Pass highlights** back to `overlayHighlightedText` prop on Page component
9. **Native renders** highlights on next draw

### Native Module Registration

Module defines multiple views:
- `RnSuperPdfDocumentView` - registered as "RnSuperPdf"
- `RnSuperPdfPageView` - registered as "RnSuperPdfPage"

### PDFium Integration

PDFium dependency added to `android/build.gradle`:
```gradle
dependencies {
  implementation 'com.github.barteksc:pdfium-android:1.9.0'
}
```

JitPack repository required (already in `example/android/build.gradle`).

## Key Conventions

### Naming Patterns

- **Module name**: "RnSuperPdf" (used for Document view registration)
- **Package namespace**: `com.mobinx.rnsuperpdf`
- **View classes**: Inherit from `ExpoView` to get proper styling support
- **Event dispatchers**: Use `by EventDispatcher()` delegation pattern (Kotlin)

### Props and Events

Props are strongly typed in `RnSuperPdf.types.ts`:
- Color props accept hex strings (`"#FFEB3B"`) but convert to Android integers
- Zoom values are percentages (100 = 100%, not 1.0)
- Coordinates are always PDF points (72 DPI)

### File Organization

- Source files in `src/` compiled to `build/` (TypeScript → JavaScript)
- Native code in `android/` and `ios/` directories
- Example app self-contained in `example/` with own dependencies
- Build output in `build/` (gitignored)

### Color Conversion

React Native uses hex colors, Android uses ARGB integers.

## Development Status

### ✅ Completed
- TypeScript type definitions
- Document and Page React components (skeleton)
- Native Android view components (structure)
- Gesture detection (pinch, pan, double-tap, long-press)
- Bitmap caching system
- Event dispatchers
- Module registration
- Example app
- README documentation

### 🚧 In Progress / TODO
- Implement actual PDFium page rendering in `onDraw()`
- Implement text extraction with bounding boxes
- Implement drag handler UI drawing
- Implement `getPageImage()` (render to base64)
- Implement `extractTextFromPage()`
- Implement `getTextBoundingBoxes()`
- Implement `searchText()`
- Link detection and click handling
- Coordinate transformation logic
- Module-level function implementations (for ref methods)
- iOS implementation with PDFKit
- Web implementation

### Known Limitations
- Android only (iOS coming later)
- Page view needs integration with Document view for actual rendering
- Ref methods not yet wired to native (need module-level functions)
- URL loading not implemented (file paths only for now)

## Testing Strategy

1. **Test with small PDFs first** (< 10 pages) before large documents
2. **Test gesture interactions** - pinch, pan, double-tap, long-press
3. **Test text selection** on different PDF types (scanned vs text-based)
4. **Test memory usage** with large PDFs using Android Profiler
5. **Test cache invalidation** - zoom in/out and verify bitmap refresh
6. **Test highlight rendering** - overlay accuracy

## Future Enhancements

- iOS support with PDFKit
- Web support with PDF.js
- Password-protected PDF support
- Annotation/markup tools
- Form filling
- Digital signatures
- Page thumbnails
- Continuous scrolling mode
- Night mode / custom themes
