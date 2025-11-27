import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;

public class RGBColorMixer extends JFrame implements ChangeListener {

    private final JSlider sR = makeSlider();
    private final JSlider sG = makeSlider();
    private final JSlider sB = makeSlider();

    private final JLabel vR = new JLabel("0");
    private final JLabel vG = new JLabel("0");
    private final JLabel vB = new JLabel("0");

    private final JTextField tfR = new JTextField("0", 4);
    private final JTextField tfG = new JTextField("0", 4);
    private final JTextField tfB = new JTextField("0", 4);

    private final JPanel preview = new JPanel();
    private final JLabel hexLabel = new JLabel("#000000");

    private final JTextField hexInput = new JTextField("#000000", 8);

    private boolean isUpdatingFromInput = false;

    public RGBColorMixer() {
        super("RGB 색상 배합기");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        // 상단 패널: HEX + RGB 입력
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("HEX:"));
        top.add(hexInput);

        top.add(new JLabel("   R:"));
        top.add(tfR);
        top.add(new JLabel("G:"));
        top.add(tfG);
        top.add(new JLabel("B:"));
        top.add(tfB);

        add(top, BorderLayout.NORTH);

        // 왼쪽 슬라이더 영역
        JPanel controls = new JPanel(new GridLayout(3, 1, 10, 10));
        controls.add(makeRow("R", sR, vR, new Color(220, 80, 80)));
        controls.add(makeRow("G", sG, vG, new Color(80, 180, 80)));
        controls.add(makeRow("B", sB, vB, new Color(80, 120, 220)));
        add(controls, BorderLayout.WEST);

        // 미리보기 영역
        preview.setPreferredSize(new Dimension(300, 200));
        preview.setBorder(BorderFactory.createTitledBorder("미리보기"));
        preview.setBackground(Color.BLACK);
        add(preview, BorderLayout.CENTER);

        // 하단 HEX 출력
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(new JLabel("HEX 코드: "));
        hexLabel.setFont(hexLabel.getFont().deriveFont(Font.BOLD, 16f));
        bottom.add(hexLabel);
        add(bottom, BorderLayout.SOUTH);

        // 슬라이더 이벤트 등록
        sR.addChangeListener(this);
        sG.addChangeListener(this);
        sB.addChangeListener(this);

        // HEX 입력 이벤트
        hexInput.addActionListener(e -> updateFromHex());

        // RGB 입력 이벤트
        tfR.addActionListener(e -> updateFromRGBFields());
        tfG.addActionListener(e -> updateFromRGBFields());
        tfB.addActionListener(e -> updateFromRGBFields());

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private static JSlider makeSlider() {
        JSlider s = new JSlider(0, 255, 0);
        s.setPaintTicks(true);
        s.setPaintLabels(true);
        s.setMajorTickSpacing(50);

        java.util.Hashtable<Integer, JLabel> table = new java.util.Hashtable<>();
        table.put(0, new JLabel("0"));
        table.put(50, new JLabel("50"));
        table.put(100, new JLabel("100"));
        table.put(150, new JLabel("150"));
        table.put(200, new JLabel("200"));
        table.put(255, new JLabel("255"));
        s.setLabelTable(table);

        return s;
    }

    private JPanel makeRow(String name, JSlider slider, JLabel valueLabel, Color tagColor) {
        JPanel row = new JPanel(new BorderLayout(8, 8));
        JLabel tag = new JLabel(" " + name + " ");
        tag.setOpaque(true);
        tag.setBackground(tagColor);
        tag.setForeground(Color.WHITE);

        row.add(tag, BorderLayout.WEST);
        row.add(slider, BorderLayout.CENTER);

        valueLabel.setPreferredSize(new Dimension(40, 20));
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(valueLabel, BorderLayout.EAST);
        return row;
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        if (isUpdatingFromInput) return;
        updatePreview();
    }

    // ⬛ HEX → 슬라이더 업데이트
    private void updateFromHex() {
        String hex = hexInput.getText().trim().replace("#", "");

        if (hex.length() != 6) {
            JOptionPane.showMessageDialog(this, "올바른 HEX 형식이 아닙니다 (예: FF00AA)");
            return;
        }

        try {
            int r = Integer.parseInt(hex.substring(0, 2), 16);
            int g = Integer.parseInt(hex.substring(2, 4), 16);
            int b = Integer.parseInt(hex.substring(4, 6), 16);

            isUpdatingFromInput = true;
            sR.setValue(r);
            sG.setValue(g);
            sB.setValue(b);
            isUpdatingFromInput = false;

            updatePreview();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "HEX 형식 오류");
        }
    }

    // ⬛ RGB 텍스트필드 → 슬라이더 업데이트
    private void updateFromRGBFields() {
        try {
            int r = Integer.parseInt(tfR.getText());
            int g = Integer.parseInt(tfG.getText());
            int b = Integer.parseInt(tfB.getText());

            if (r < 0 || r > 255 || g < 0 || g > 255 || b < 0 || b > 255) {
                JOptionPane.showMessageDialog(this, "RGB 값은 0~255 범위여야 합니다.");
                return;
            }

            isUpdatingFromInput = true;
            sR.setValue(r);
            sG.setValue(g);
            sB.setValue(b);
            isUpdatingFromInput = false;

            updatePreview();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "RGB 값은 숫자여야 합니다.");
        }
    }

    private void updatePreview() {
        int r = sR.getValue();
        int g = sG.getValue();
        int b = sB.getValue();

        vR.setText(String.valueOf(r));
        vG.setText(String.valueOf(g));
        vB.setText(String.valueOf(b));

        tfR.setText(String.valueOf(r));
        tfG.setText(String.valueOf(g));
        tfB.setText(String.valueOf(b));

        Color color = new Color(r, g, b);
        preview.setBackground(color);

        String hex = String.format("#%02X%02X%02X", r, g, b);
        hexLabel.setText(hex);
        hexInput.setText(hex);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RGBColorMixer::new);
    }
}
