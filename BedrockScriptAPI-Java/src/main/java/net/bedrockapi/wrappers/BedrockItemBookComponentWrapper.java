package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemBookComponentWrapper {

    public BedrockItemBookComponentWrapper() {}

    @HostAccess.Export
    public String contents() {
        throw new UnsupportedOperationException("ItemBookComponent.contents not implemented");
    }

    @HostAccess.Export
    public boolean isSigned() {
        throw new UnsupportedOperationException("ItemBookComponent.isSigned not implemented");
    }

    @HostAccess.Export
    public double pageCount() {
        throw new UnsupportedOperationException("ItemBookComponent.pageCount not implemented");
    }

    @HostAccess.Export
    public Object rawContents() {
        throw new UnsupportedOperationException("ItemBookComponent.rawContents not implemented");
    }

    @HostAccess.Export
    public String getPageContent(double pageIndex) {
        throw new UnsupportedOperationException("ItemBookComponent.getPageContent not implemented");
    }

    @HostAccess.Export
    public Object getRawPageContent(double pageIndex) {
        throw new UnsupportedOperationException("ItemBookComponent.getRawPageContent not implemented");
    }

    @HostAccess.Export
    public void insertPage(double pageIndex, String content) {
        throw new UnsupportedOperationException("ItemBookComponent.insertPage not implemented");
    }

    @HostAccess.Export
    public void removePage(double pageIndex) {
        throw new UnsupportedOperationException("ItemBookComponent.removePage not implemented");
    }

    @HostAccess.Export
    public void setContents(String contents) {
        throw new UnsupportedOperationException("ItemBookComponent.setContents not implemented");
    }

    @HostAccess.Export
    public void setPageContent(double pageIndex, String content) {
        throw new UnsupportedOperationException("ItemBookComponent.setPageContent not implemented");
    }

    @HostAccess.Export
    public void signBook(String title, String author) {
        throw new UnsupportedOperationException("ItemBookComponent.signBook not implemented");
    }
}
