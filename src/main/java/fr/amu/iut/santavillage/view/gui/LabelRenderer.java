package fr.amu.iut.santavillage.view.gui;

import java.awt.Component;
import java.util.function.Function;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

/**
 * Displays the items of a list or a combo box with a given text.
 *
 * @param <T> the type of the items
 * @author Ombeline Chaud
 * @version 1.0
 */
final class LabelRenderer<T> extends DefaultListCellRenderer {

    private static final long serialVersionUID = 1L;

    private final transient Function<? super T, String> label;

    /**
     * Creates the renderer.
     *
     * @param label how to display an item
     */
    LabelRenderer(Function<? super T, String> label) {
        this.label = label;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
            boolean focused) {
        String text = value == null ? "" : label.apply((T) value);
        return super.getListCellRendererComponent(list, text, index, selected, focused);
    }
}
