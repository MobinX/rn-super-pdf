# Testing Guide for rn-super-pdf

## Quick Start

### 1. Build the Module

```bash
cd /path/to/rn-super-pdf
bun run build
# or: npm run build
```

### 2. Run Example App

```bash
cd example
bun install  # Install dependencies (including expo-document-picker)
bun run android  # For Android
# or: bun run ios  # For iOS (when implemented)
```

### 3. Test the App

When the app launches, you'll see a welcome screen:

1. **Tap "Select PDF Document"** - Opens the device's file picker
2. **Choose any PDF** from your device
3. **PDF loads automatically** with all features enabled

## What to Test

### ✅ Basic Functionality
- [ ] PDF loads successfully
- [ ] Multiple pages render correctly
- [ ] Document info shows correct page count

### ✅ Gesture Controls
- [ ] **Pinch to zoom** - Use two fingers to zoom in/out
- [ ] **Pan** - Scroll around when zoomed in
- [ ] **Double-tap** - Quick zoom toggle between 100% and 200%

### ✅ Text Selection
- [ ] **Long-press** on text to start selection
- [ ] **Drag** to expand selection area
- [ ] **Release** to see selected text in alert
- [ ] **Yellow selection box** appears during drag
- [ ] **Circular drag handles** at selection corners

### ✅ UI Controls
- [ ] **Zoom In (+50%)** button works
- [ ] **Zoom Out (-50%)** button works
- [ ] **Get Page Image** exports page as base64
- [ ] **Extract Text** shows text from first page
- [ ] **Change PDF** lets you load a different document

### ✅ Events & Callbacks
- [ ] Zoom level updates in UI when pinching
- [ ] Selected text displays in yellow banner
- [ ] Page count shows correctly after load
- [ ] Alerts show for text selection and errors

## Test PDFs

Try different types of PDFs:

1. **Text-based PDF** (e.g., book, article)
   - Test text selection
   - Test text extraction
   
2. **Image-heavy PDF** (e.g., scanned document)
   - Test rendering quality
   - Test zoom performance
   
3. **Large PDF** (100+ pages)
   - Test memory usage
   - Test scrolling performance
   - Test page caching

4. **Small PDF** (1-5 pages)
   - Basic functionality test
   - Quick validation

## Expected Behavior

### On Load
```
✅ Alert: "PDF Loaded - Document has X pages"
✅ UI shows correct page count
✅ First few pages (max 5) render automatically
```

### On Text Selection
```
✅ Long-press starts selection (yellow box appears)
✅ Drag expands selection (handles move with touch)
✅ Release shows alert with selected text
✅ Selected text appears in yellow banner below controls
```

### On Zoom
```
✅ Pinch: Smooth zoom 50%-500%
✅ UI updates zoom percentage in real-time
✅ Pages re-render at new zoom level (cache clears)
```

### On Pan
```
✅ Smooth scrolling when zoomed in
✅ No pan when at 100% zoom
```

## Common Issues & Solutions

### PDF Doesn't Load
- **Check**: File path is correct (use document picker)
- **Check**: PDF is not password-protected
- **Check**: File has read permissions

### Text Selection Not Working
- **Try**: Long-press (hold for 1 second) before dragging
- **Check**: PDF contains actual text (not scanned image)

### Performance Issues
- **Check**: PDF size (very large PDFs may be slow first time)
- **Check**: Device specs (test on physical device, not emulator)
- **Note**: First render caches pages, subsequent views are faster

### Blank Pages
- **Check**: PDF is valid (try opening in another PDF viewer)
- **Check**: Page index is within document range
- **Try**: Different PDF file

## Sample PDFs for Testing

You can use:
1. **Any PDF from your device** (documents, downloads, etc.)
2. **Generate a test PDF** using a word processor
3. **Download sample PDFs** from the internet (check licensing)

## Performance Metrics to Monitor

- **Memory Usage**: Should stay under 100MB for typical documents
- **Frame Rate**: Should maintain 60fps during gestures
- **Cache Efficiency**: Revisiting pages should be instant
- **Initial Load**: Should complete within 2-3 seconds for typical PDFs

## Debugging

### Enable Logs
Check Android Logcat for detailed logs:
```bash
adb logcat | grep -i "pdf\|pdfium\|rnsuperpdf"
```

### React Native Debugger
```tsx
// Add to your component
onDocumentLoaded={(count) => {
  console.log('Loaded:', count);
}}

onDocumentError={(error) => {
  console.error('Error:', error);
}}

onUserDragEnd={(x1, y1, x2, y2, text) => {
  console.log('Selected:', text);
}}
```

## Success Criteria

✅ All gestures work smoothly (60fps)
✅ Text selection extracts correct text
✅ Zoom works within limits (50-500%)
✅ Multiple PDFs can be loaded consecutively
✅ No memory leaks after closing/reopening PDFs
✅ UI remains responsive during operations

## Next Steps After Testing

1. **Report any issues** you encounter
2. **Share your test results** (device, Android version, PDF types)
3. **Suggest improvements** or missing features
4. **Test on different devices** (various screen sizes, Android versions)

---

**Happy Testing!** 🎉

If you encounter any issues, check the native logs and React Native console for detailed error messages.
