import React, { forwardRef, useImperativeHandle, useRef } from 'react';
import { requireNativeView } from 'expo';
import { DocumentProps, DocumentMethods } from './RnSuperPdf.types';
import RnSuperPdfModule from './RnSuperPdfModule';

// Import native Document view
const NativeDocumentView = requireNativeView('RnSuperPdf');

const Document = forwardRef<DocumentMethods, DocumentProps>((props, ref) => {
  const {
    path,
    isPathUrl = false,
    zoomLevel = 100,
    minZoom = 50,
    maxZoom = 500,
    onZoomChange,
    onPanChange,
    onUserDragStart,
    onUserDragEnd,
    dragBGColor = '#FFEB3B',
    dragTextColor = '#000000',
    handlerColor = '#FFC107',
    onLinkClicked,
    onDocumentLoaded,
    onDocumentError,
    style,
    children,
  } = props;

  const nativeViewRef = useRef(null);

  useImperativeHandle(ref, () => ({
    async getPageImage(pageIndex: number): Promise<string> {
      try {
        return await RnSuperPdfModule.getPageImage(pageIndex);
      } catch (error) {
        console.error('Failed to get page image:', error);
        return '';
      }
    },
    setZoom(percentage: number): void {
      try {
        RnSuperPdfModule.setZoom(percentage);
      } catch (error) {
        console.error('Failed to set zoom:', error);
      }
    },
    getZoom(): number {
      try {
        return RnSuperPdfModule.getZoom();
      } catch (error) {
        console.error('Failed to get zoom:', error);
        return 100;
      }
    },
    getPageCount(): number {
      try {
        return RnSuperPdfModule.getPageCount();
      } catch (error) {
        console.error('Failed to get page count:', error);
        return 0;
      }
    },
    async getPageDimensions(pageIndex: number) {
      try {
        return await RnSuperPdfModule.getPageDimensions(pageIndex);
      } catch (error) {
        console.error('Failed to get page dimensions:', error);
        return { width: 0, height: 0 };
      }
    },
    async extractTextFromPage(pageIndex: number): Promise<string> {
      try {
        return await RnSuperPdfModule.extractTextFromPage(pageIndex);
      } catch (error) {
        console.error('Failed to extract text:', error);
        return '';
      }
    },
    async getTextBoundingBoxes(pageIndex: number) {
      try {
        return await RnSuperPdfModule.getTextBoundingBoxes(pageIndex);
      } catch (error) {
        console.error('Failed to get text bounding boxes:', error);
        return [];
      }
    },
    async searchText(query: string) {
      try {
        return await RnSuperPdfModule.searchText(query);
      } catch (error) {
        console.error('Failed to search text:', error);
        return [];
      }
    },
    scrollToPage(pageIndex: number): void {
      try {
        RnSuperPdfModule.scrollToPage(pageIndex);
      } catch (error) {
        console.error('Failed to scroll to page:', error);
      }
    },
  }));

  // Convert hex colors to ARGB integers for Android
  const convertColor = (hex: string): number => {
    const rgb = hex.replace('#', '');
    return parseInt(rgb, 16);
  };

  return (
    <NativeDocumentView
      ref={nativeViewRef}
      path={path}
      isPathUrl={isPathUrl}
      zoomLevel={zoomLevel}
      minZoom={minZoom}
      maxZoom={maxZoom}
      dragBGColor={convertColor(dragBGColor)}
      dragTextColor={convertColor(dragTextColor)}
      handlerColor={convertColor(handlerColor)}
      onZoomChange={(event: any) => onZoomChange?.(event.nativeEvent.zoomPercentage)}
      onPanChange={(event: any) => {
        const { offsetX, offsetY } = event.nativeEvent;
        onPanChange?.(offsetX, offsetY);
      }}
      onUserDragStart={(event: any) => {
        const { startX, startY, endX, endY } = event.nativeEvent;
        onUserDragStart?.(startX, startY, endX, endY);
      }}
      onUserDragEnd={(event: any) => {
        const { startX, startY, endX, endY, highlightedText, highlightedTextPositions } = event.nativeEvent;
        onUserDragEnd?.(startX, startY, endX, endY, highlightedText, highlightedTextPositions);
      }}
      onLinkClicked={(event: any) => onLinkClicked?.(event.nativeEvent.link)}
      onDocumentLoaded={(event: any) => onDocumentLoaded?.(event.nativeEvent.pageCount)}
      onDocumentError={(event: any) => onDocumentError?.(event.nativeEvent.error)}
      style={style}
    >
      {children}
    </NativeDocumentView>
  );
});

Document.displayName = 'Document';

export default Document;
