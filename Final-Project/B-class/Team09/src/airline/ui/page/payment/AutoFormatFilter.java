package airline.ui.page.payment;

import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import java.util.function.UnaryOperator;

/**
 * 입력칸에 글자가 들어오거나 지워질 때마다 전체 내용을 정해진 서식으로 다시 맞추는 필터.
 *
 * [Swing 기법] DocumentFilter
 *   JTextField의 내용(Document)이 바뀌기 "직전"에 끼어들어 바뀔 내용을 고칠 수 있다.
 *   여기서는 "바뀐 뒤의 전체 문자열"을 미리 계산하고, 서식 함수(InputFormats)를 적용한 결과로 통째로 바꾼다.
 *   그래서 사용자가 붙여넣기를 하든 문자를 섞어 치든 항상 올바른 모양만 남는다.
 *
 * 사용법: AutoFormatFilter.install(cardField, InputFormats::cardNumber);
 */
public class AutoFormatFilter extends DocumentFilter {

    private final UnaryOperator<String> formatter;

    /** 입력 문자열을 고치는 규칙(formatter)을 받아 필터를 만든다. */
    public AutoFormatFilter(UnaryOperator<String> formatter) {
        this.formatter = formatter;
    }

    /** 입력칸에 서식 필터를 붙인다. JTextField, JPasswordField 모두 가능 */
    public static void install(JTextComponent field, UnaryOperator<String> formatter) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new AutoFormatFilter(formatter));
    }

    /** 글자를 끼워 넣을 때 (타이핑) */
    @Override
    public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr) throws BadLocationException {
        String current = currentText(fb);
        apply(fb, current.substring(0, offset) + text + current.substring(offset));
    }

    /** 선택 영역을 다른 글자로 바꿀 때 (선택 후 타이핑, 붙여넣기) */
    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        String current = currentText(fb);
        String inserted = text == null ? "" : text;
        apply(fb, current.substring(0, offset) + inserted + current.substring(offset + length));
    }

    /** 글자를 지울 때 (Backspace, Delete) */
    @Override
    public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        String current = currentText(fb);
        apply(fb, current.substring(0, offset) + current.substring(offset + length));
    }

    /** 바뀔 문자열에 서식을 적용하고, 입력칸 내용을 통째로 그 결과로 바꾼다. */
    private void apply(FilterBypass fb, String proposed) throws BadLocationException {
        String formatted = formatter.apply(proposed);
        // fb(FilterBypass)로 바꾸면 이 필터를 다시 거치지 않는다 → 무한 반복 없음
        fb.replace(0, fb.getDocument().getLength(), formatted, null);
    }

    /** 입력칸의 현재 전체 문자열을 읽는다. */
    private static String currentText(FilterBypass fb) throws BadLocationException {
        return fb.getDocument().getText(0, fb.getDocument().getLength());
    }
}
