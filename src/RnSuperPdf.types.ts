import type { StyleProp, ViewStyle } from 'react-native';

// ============================================================================
// Document Component Types
// ============================================================================

export type HighlightData = {
  startX: number;
  startY: number;
  endX: number;
  endY: number;
  text: string;
  color: string;
};

export type TextBox = {
  x: number;
  y: number;
  width: number;
  height: number;
  text: string;
};

export type PageDimensions = {
  width: number;
  height: number;
};

export type SearchResult = {
  pageIndex: number;
  text: string;
  startX: number;
  startY: number;
  endX: number;
  endY: number;
};

export type DocumentMethods = {
  getPageImage(pageIndex: number): Promise<string>;
  setZoom(percentage: number): void;
  getZoom(): number;
  getPageCount(): number;
  getPageDimensions(pageIndex: number): Promise<PageDimensions>;
  extractTextFromPage(pageIndex: number): Promise<string>;
  getTextBoundingBoxes(pageIndex: number): Promise<TextBox[]>;
  searchText(query: string): Promise<SearchResult[]>;
  scrollToPage(pageIndex: number): void;
};

export type DocumentProps = {
  path: string;
  isPathUrl?: boolean;
  zoomLevel?: number;
  minZoom?: number;
  maxZoom?: number;
  onZoomChange?: (zoomPercentage: number) => void;
  onPanChange?: (offsetX: number, offsetY: number) => void;
  onUserDragStart?: (startX: number, startY: number, endX: number, endY: number) => void;
  onUserDragEnd?: (
    startX: number,
    startY: number,
    endX: number,
    endY: number,
    highlightedText: string,
    highlightedTextPositions: TextBox[]
  ) => void;
  dragBGColor?: string;
  dragTextColor?: string;
  handlerColor?: string;
  onLinkClicked?: (link: string) => void;
  onDocumentLoaded?: (pageCount: number) => void;
  onDocumentError?: (error: string) => void;
  style?: StyleProp<ViewStyle>;
  children?: React.ReactNode;
};

// ============================================================================
// Page Component Types
// ============================================================================

export type PageProps = {
  index: number;
  overlayHighlightedText?: HighlightData[];
  style?: StyleProp<ViewStyle>;
};

// ============================================================================
// Native Module Events (Legacy - for reference)
// ============================================================================

export type OnLoadEventPayload = {
  url: string;
};

export type RnSuperPdfModuleEvents = {
  onChange: (params: ChangeEventPayload) => void;
};

export type ChangeEventPayload = {
  value: string;
};

export type RnSuperPdfViewProps = {
  url: string;
  onLoad: (event: { nativeEvent: OnLoadEventPayload }) => void;
  style?: StyleProp<ViewStyle>;
};
