package org.dflib.jupyter.render;

import org.dflib.GroupBy;
import org.dflib.jjava.jupyter.kernel.display.RenderContext;
import org.dflib.jjava.jupyter.kernel.display.RenderFunction;
import org.dflib.jjava.jupyter.kernel.display.mime.MIMEType;
import org.dflib.print.Printer;

/**
 * @since 2.0.0
 */
public class GroupByRenderer implements RenderFunction<GroupBy> {

    private final Printer printer;

    public GroupByRenderer(Printer printer) {
        this.printer = printer;
    }

    @Override
    public void render(GroupBy gb, RenderContext context) {
        context.renderIfRequested(MIMEType.TEXT_PLAIN, () -> printer.print(gb));
    }
}
