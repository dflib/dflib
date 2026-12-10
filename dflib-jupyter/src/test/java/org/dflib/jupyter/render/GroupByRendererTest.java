package org.dflib.jupyter.render;

import org.dflib.DataFrame;
import org.dflib.GroupBy;
import org.dflib.jjava.jupyter.kernel.display.DisplayData;
import org.dflib.jjava.jupyter.kernel.display.Renderer;
import org.dflib.jjava.jupyter.kernel.display.mime.MIMEType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GroupByRendererTest {

    private static final String LS = System.lineSeparator();

    private Object render(GroupBy gb) {
        Renderer renderer = new Renderer();
        renderer.createRegistration(GroupBy.class)
                .preferring(MIMEType.TEXT_PLAIN)
                .supporting(MIMEType.TEXT_PLAIN)
                .register(new GroupByRenderer(new MutableTabularPrinter()));

        DisplayData data = renderer.render(gb);
        return data.getData(MIMEType.TEXT_PLAIN);
    }

    @Test
    public void render() {
        DataFrame df = DataFrame.foldByRow("a", "b").of(
                "x", 1,
                "x", 2,
                "y", 3);

        assertEquals(LS +
                        "[0] a b" + LS +
                        "--- - -" + LS +
                        "x   x 1" + LS +
                        "    x 2" + LS +
                        LS +
                        "y   y 3" + LS +
                        "2 groups, 3 rows x 2 columns",
                render(df.group("a")));
    }
}
