import React, { useRef, useState } from 'react';
import { Document, Page, DocumentMethods } from 'rn-super-pdf';
import { Button, SafeAreaView, ScrollView, Text, View, StyleSheet, Alert, TouchableOpacity } from 'react-native';
import * as DocumentPicker from 'expo-document-picker';

export default function App() {
  const docRef = useRef<DocumentMethods>(null);
  const [zoomLevel, setZoomLevel] = useState(100);
  const [pageCount, setPageCount] = useState(0);
  const [pdfPath, setPdfPath] = useState<string | null>(null);
  const [selectedText, setSelectedText] = useState('');

  const pickDocument = async () => {
    try {
      const result = await DocumentPicker.getDocumentAsync({
        type: 'application/pdf',
        copyToCacheDirectory: true,
      });

      if (result.canceled) {
        return;
      }

      if (result.assets && result.assets.length > 0) {
        const asset = result.assets[0];
        setPdfPath(asset.uri);
        setPageCount(0); // Reset count
        setSelectedText('');
        Alert.alert('PDF Selected', `Opening: ${asset.name}`);
      }
    } catch (error) {
      Alert.alert('Error', `Failed to pick document: ${error}`);
    }
  };

  const handleZoomIn = () => {
    const newZoom = Math.min(zoomLevel + 50, 500);
    setZoomLevel(newZoom);
  };

  const handleZoomOut = () => {
    const newZoom = Math.max(zoomLevel - 50, 50);
    setZoomLevel(newZoom);
  };

  const handleGetPageImage = async () => {
    try {
      const base64Image = await docRef.current?.getPageImage(0);
      Alert.alert('Page Image', `Got base64 image with length: ${base64Image?.length || 0}`);
    } catch (error) {
      Alert.alert('Error', String(error));
    }
  };

  const handleExtractText = async () => {
    try {
      const text = await docRef.current?.extractTextFromPage(0);
      Alert.alert('Extracted Text', text || 'No text found', [{ text: 'OK' }], {
        cancelable: true,
      });
    } catch (error) {
      Alert.alert('Error', String(error));
    }
  };

  if (!pdfPath) {
    return (
      <SafeAreaView style={styles.container}>
        <View style={styles.welcomeContainer}>
          <Text style={styles.welcomeTitle}>📄 rn-super-pdf Demo</Text>
          <Text style={styles.welcomeSubtitle}>
            Select a PDF document to get started
          </Text>
          
          <TouchableOpacity style={styles.pickButton} onPress={pickDocument}>
            <Text style={styles.pickButtonText}>📁 Select PDF Document</Text>
          </TouchableOpacity>

          <View style={styles.featuresContainer}>
            <Text style={styles.featuresTitle}>Features:</Text>
            <Text style={styles.featureItem}>✅ Pinch to zoom (50%-500%)</Text>
            <Text style={styles.featureItem}>✅ Pan to navigate</Text>
            <Text style={styles.featureItem}>✅ Double-tap to zoom</Text>
            <Text style={styles.featureItem}>✅ Long-press to select text</Text>
            <Text style={styles.featureItem}>✅ Custom highlights</Text>
            <Text style={styles.featureItem}>✅ Text extraction</Text>
            <Text style={styles.featureItem}>✅ Base64 export</Text>
          </View>
        </View>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.controls}>
        <View style={styles.headerRow}>
          <Text style={styles.header}>rn-super-pdf</Text>
          <Button title="Change PDF" onPress={pickDocument} />
        </View>
        
        <View style={styles.buttonRow}>
          <Button title="Zoom In (+50%)" onPress={handleZoomIn} />
          <Button title="Zoom Out (-50%)" onPress={handleZoomOut} />
        </View>

        <View style={styles.buttonRow}>
          <Button title="Get Page Image" onPress={handleGetPageImage} />
          <Button title="Extract Text" onPress={handleExtractText} />
        </View>
        
        <Text style={styles.info}>
          Zoom: {zoomLevel}% | Pages: {pageCount}
        </Text>
        
        {selectedText ? (
          <View style={styles.selectedTextContainer}>
            <Text style={styles.selectedTextLabel}>Selected:</Text>
            <Text style={styles.selectedText} numberOfLines={2}>
              {selectedText}
            </Text>
          </View>
        ) : null}
      </View>

      <ScrollView style={styles.scrollView}>
        <Document
          ref={docRef}
          path={pdfPath}
          isPathUrl={false}
          zoomLevel={zoomLevel}
          minZoom={50}
          maxZoom={500}
          onZoomChange={(zoom) => {
            console.log('Zoom changed:', zoom);
            setZoomLevel(Math.round(zoom));
          }}
          onPanChange={(x, y) => {
            console.log('Pan:', x, y);
          }}
          onUserDragStart={(startX, startY, endX, endY) => {
            console.log('Drag start:', { startX, startY, endX, endY });
          }}
          onUserDragEnd={(startX, startY, endX, endY, text, positions) => {
            console.log('Selected text:', text);
            setSelectedText(text || 'No text selected');
            if (text) {
              Alert.alert('Text Selected', text);
            }
          }}
          dragBGColor="#FFEB3B"
          dragTextColor="#000000"
          handlerColor="#FFC107"
          onLinkClicked={(link) => {
            Alert.alert('Link Clicked', link);
          }}
          onDocumentLoaded={(count) => {
            console.log('Document loaded with', count, 'pages');
            setPageCount(count);
            Alert.alert('PDF Loaded', `Document has ${count} pages`);
          }}
          onDocumentError={(error) => {
            Alert.alert('Document Error', error);
          }}
          style={styles.document}
        >
          {/* Render first few pages as demo */}
          {Array.from({ length: Math.min(pageCount, 5) }).map((_, index) => (
            <View key={index}>
              <Text style={styles.pageLabel}>Page {index + 1}</Text>
              <Page
                index={index}
                overlayHighlightedText={
                  index === 0
                    ? [
                        {
                          startX: 100,
                          startY: 100,
                          endX: 300,
                          endY: 150,
                          text: 'Example highlight',
                          color: '#FFFF0080',
                        },
                      ]
                    : []
                }
                style={styles.page}
              />
            </View>
          ))}
        </Document>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f5f5f5',
  },
  welcomeContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    padding: 24,
  },
  welcomeTitle: {
    fontSize: 32,
    fontWeight: 'bold',
    marginBottom: 8,
    textAlign: 'center',
  },
  welcomeSubtitle: {
    fontSize: 16,
    color: '#666',
    marginBottom: 32,
    textAlign: 'center',
  },
  pickButton: {
    backgroundColor: '#2196F3',
    paddingHorizontal: 32,
    paddingVertical: 16,
    borderRadius: 12,
    marginBottom: 32,
    elevation: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.25,
    shadowRadius: 4,
  },
  pickButtonText: {
    color: '#fff',
    fontSize: 18,
    fontWeight: '600',
  },
  featuresContainer: {
    width: '100%',
    backgroundColor: '#fff',
    padding: 20,
    borderRadius: 12,
    elevation: 2,
  },
  featuresTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 12,
  },
  featureItem: {
    fontSize: 14,
    color: '#444',
    marginBottom: 8,
  },
  controls: {
    padding: 16,
    backgroundColor: '#fff',
    borderBottomWidth: 1,
    borderBottomColor: '#ddd',
  },
  headerRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },
  header: {
    fontSize: 20,
    fontWeight: 'bold',
  },
  buttonRow: {
    flexDirection: 'row',
    justifyContent: 'space-around',
    marginBottom: 8,
    gap: 8,
  },
  info: {
    fontSize: 14,
    color: '#666',
    textAlign: 'center',
    marginTop: 8,
  },
  selectedTextContainer: {
    marginTop: 12,
    padding: 8,
    backgroundColor: '#FFFDE7',
    borderRadius: 8,
    borderLeftWidth: 3,
    borderLeftColor: '#FFC107',
  },
  selectedTextLabel: {
    fontSize: 12,
    fontWeight: '600',
    color: '#666',
    marginBottom: 4,
  },
  selectedText: {
    fontSize: 14,
    color: '#333',
  },
  scrollView: {
    flex: 1,
  },
  document: {
    flex: 1,
  },
  page: {
    height: 500,
    marginVertical: 8,
    backgroundColor: '#fff',
    borderRadius: 8,
    marginHorizontal: 16,
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.2,
    shadowRadius: 2,
  },
  pageLabel: {
    fontSize: 16,
    fontWeight: '600',
    padding: 16,
    paddingBottom: 8,
    color: '#333',
    marginHorizontal: 16,
  },
});

