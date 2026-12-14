package org.dflib.print;

import java.io.IOException;

abstract class TabularAppendable {

    protected Appendable out;
    protected int maxColumnChars;
    protected int maxRows;

    public TabularAppendable(Appendable out, int maxRows, int maxColumnChars) {
        this.out = out;
        this.maxColumnChars = maxColumnChars;
        this.maxRows = maxRows;
    }

    protected void printNewLine() throws IOException {
        out.append(System.lineSeparator());
    }

    protected void printHeader(TabularSeriesSplit colsSplit) throws IOException {

        // since tabular printer is multiline, start with a line break to ensure logger-induced prefixes don't break
        // table alignment
        printNewLine();
        printRow(colsSplit, 0);
        printNewLine();
        printHeaderSeparator(colsSplit);
    }

    protected void printRowsSeparator() throws IOException {
        printNewLine();
        out.append("...");
    }

    private void printHeaderSeparator(TabularSeriesSplit colsSplit) throws IOException {

        int lw = colsSplit.left().length;
        for (int i = 0; i < lw; i++) {
            if (i > 0) {
                out.append(" ");
            }
            colsSplit.left()[i].printSeparatorTo(out);
        }

        if (colsSplit.truncated()) {
            out.append("    ");
        }

        int rw = colsSplit.right().length;
        for (int i = 0; i < rw; i++) {
            out.append(" ");
            colsSplit.right()[i].printSeparatorTo(out);
        }
    }

    protected void printRow(TabularSeriesSplit colsSplit, int pos) throws IOException {
        int lw = colsSplit.left().length;
        for (int i = 0; i < lw; i++) {
            if (i > 0) {
                out.append(" ");
            }
            colsSplit.left()[i].printTo(out, pos);
        }

        if (colsSplit.truncated()) {
            out.append(" ...");
        }

        int rw = colsSplit.right().length;
        for (int i = 0; i < rw; i++) {
            out.append(" ");
            colsSplit.right()[i].printTo(out, pos);
        }
    }
}
