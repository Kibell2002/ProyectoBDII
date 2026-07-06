package view.widgets;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CSelectionGroup extends JPanel {

    public enum SelectionMode {
        SINGLE,
        MULTIPLE
    }

    public enum Orientation {
        HORIZONTAL,
        VERTICAL
    }

    private final List<CSelectionOption> options =
            new ArrayList<>();

    private final SelectionMode mode;

    public CSelectionGroup(
            SelectionMode mode,
            Orientation orientation
    ) {

        this.mode = mode;

        setOpaque(false);

        if (orientation == Orientation.HORIZONTAL) {

            setLayout(
                    new GridLayout(
                            1,
                            0,
                            15,
                            0
                    )
            );
        }
        else {

            setLayout(
                    new GridLayout(
                            0,
                            1,
                            0,
                            15
                    )
            );
        }
    }

    public void addOption(
            CSelectionOption option
    ) {

        options.add(option);

        option.addActionListener(e -> {

            if (mode == SelectionMode.SINGLE) {

                for (CSelectionOption current : options) {

                    current.setSelectedState(false);
                }

                option.setSelectedState(true);
            }
            else {

                option.setSelectedState(
                        !option.isSelectedState()
                );
            }
        });

        add(option);
    }

    public String getSelectedOptionText() {
        for (CSelectionOption option : options) {
            if (option.isSelectedState()) {
                return option.getOptionText();
            }
        }
        return null;
    }
}