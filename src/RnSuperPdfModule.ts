import { NativeModule, requireNativeModule } from 'expo';

import { RnSuperPdfModuleEvents } from './RnSuperPdf.types';

declare class RnSuperPdfModule extends NativeModule<RnSuperPdfModuleEvents> {
  PI: number;
  hello(): string;
  setValueAsync(value: string): Promise<void>;
  
  // PDF Document methods
  getPageImage(pageIndex: number): Promise<string>;
  setZoom(percentage: number): void;
  getZoom(): number;
  getPageCount(): number;
  getPageDimensions(pageIndex: number): Promise<{ width: number; height: number }>;
  extractTextFromPage(pageIndex: number): Promise<string>;
  getTextBoundingBoxes(pageIndex: number): Promise<Array<{
    x: number;
    y: number;
    width: number;
    height: number;
    text: string;
  }>>;
  searchText(query: string): Promise<Array<{
    pageIndex: number;
    text: string;
    startX: number;
    startY: number;
    endX: number;
    endY: number;
  }>>;
  scrollToPage(pageIndex: number): void;
}

// This call loads the native module object from the JSI.
export default requireNativeModule<RnSuperPdfModule>('RnSuperPdf');
