package com.mobinx.rnsuperpdf

import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition

class RnSuperPdfModule : Module() {
  // Keep reference to active document view for module-level functions
  private var activeDocumentView: RnSuperPdfDocumentView? = null
  
  override fun definition() = ModuleDefinition {
    Name("RnSuperPdf")

    // ========================================================================
    // Document View - Main PDF viewer component
    // ========================================================================
    
    View(RnSuperPdfDocumentView::class) {
      // Lifecycle callbacks
      OnViewDidUpdateProps { view: RnSuperPdfDocumentView ->
        // Keep reference to the view for module functions
        activeDocumentView = view
      }
      
      // Props
      Prop("path") { view: RnSuperPdfDocumentView, path: String ->
        view.loadDocument(path, false)
      }
      
      Prop("isPathUrl") { view: RnSuperPdfDocumentView, isPathUrl: Boolean ->
        // This will be used in conjunction with path
      }
      
      Prop("zoomLevel") { view: RnSuperPdfDocumentView, zoomLevel: Float ->
        view.setZoomPercentage(zoomLevel)
      }
      
      Prop("minZoom") { view: RnSuperPdfDocumentView, minZoom: Float ->
        view.setMinZoom(minZoom)
      }
      
      Prop("maxZoom") { view: RnSuperPdfDocumentView, maxZoom: Float ->
        view.setMaxZoom(maxZoom)
      }
      
      Prop("dragBGColor") { view: RnSuperPdfDocumentView, color: Int ->
        view.setDragBGColor(color)
      }
      
      Prop("dragTextColor") { view: RnSuperPdfDocumentView, color: Int ->
        view.setDragTextColor(color)
      }
      
      Prop("handlerColor") { view: RnSuperPdfDocumentView, color: Int ->
        view.setHandlerColor(color)
      }
      
      // Events
      Events(
        "onZoomChange",
        "onPanChange",
        "onUserDragStart",
        "onUserDragEnd",
        "onLinkClicked",
        "onDocumentLoaded",
        "onDocumentError"
      )
    }
    
    // ========================================================================
    // Page View - Individual page component
    // ========================================================================
    
    View(RnSuperPdfPageView::class) {
      Prop("index") { view: RnSuperPdfPageView, index: Int ->
        view.setPageIndex(index)
      }
      
      Prop("overlayHighlightedText") { view: RnSuperPdfPageView, highlights: List<Map<String, Any>> ->
        view.setHighlights(highlights)
      }
    }
    
    // ========================================================================
    // Module Functions - For ref methods
    // ========================================================================
    
    AsyncFunction("getPageImage") { pageIndex: Int ->
      activeDocumentView?.getPageImage(pageIndex) ?: ""
    }
    
    Function("setZoom") { percentage: Float ->
      activeDocumentView?.setZoomPercentage(percentage)
    }
    
    Function("getZoom") {
      activeDocumentView?.getZoomPercentage() ?: 100f
    }
    
    Function("getPageCount") {
      activeDocumentView?.getPageCount() ?: 0
    }
    
    AsyncFunction("getPageDimensions") { pageIndex: Int ->
      activeDocumentView?.getPageDimensions(pageIndex) ?: mapOf("width" to 0, "height" to 0)
    }
    
    AsyncFunction("extractTextFromPage") { pageIndex: Int ->
      activeDocumentView?.extractTextFromPage(pageIndex) ?: ""
    }
    
    AsyncFunction("getTextBoundingBoxes") { pageIndex: Int ->
      activeDocumentView?.getTextBoundingBoxes(pageIndex) ?: emptyList<Map<String, Any>>()
    }
    
    AsyncFunction("searchText") { query: String ->
      activeDocumentView?.searchText(query) ?: emptyList<Map<String, Any>>()
    }
    
    Function("scrollToPage") { pageIndex: Int ->
      activeDocumentView?.scrollToPage(pageIndex)
    }
    
    Function("hello") {
      return "Hello from rn-super-pdf! 👋"
    }
  }
}
