// Reexport the native module. On web, it will be resolved to RnSuperPdfModule.web.ts
// and on native platforms to RnSuperPdfModule.ts
export { default } from './RnSuperPdfModule';
export { default as RnSuperPdfView } from './RnSuperPdfView';
export { default as Document } from './Document';
export { default as Page } from './Page';
export * from  './RnSuperPdf.types';
