/*
 * Copyright 2013-2026 consulo.io
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.github.intellij.dlanguage.formatting;

import consulo.application.ReadAction;
import consulo.application.WriteAction;
import consulo.application.internal.TransferredWriteActionService;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.codeStyle.CodeStyleManager;
import consulo.language.codeStyle.CodeStyleSettings;
import consulo.language.codeStyle.CodeStyleSettingsManager;
import consulo.language.codeStyle.CommonCodeStyleSettings;
import consulo.language.codeStyle.internal.state.CodeStyleSchemeState;
import consulo.language.codeStyle.internal.state.CodeStyleXml;
import consulo.language.codeStyle.property.CodeStyleDescription;
import consulo.language.codeStyle.property.CodeStyleProperty;
import consulo.language.codeStyle.property.CodeStyleValues;
import consulo.language.codeStyle.property.StandardCodeStyle;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiFile;
import consulo.project.Project;
import consulo.undoRedo.CommandProcessor;
import consulo.util.jdom.JDOMUtil;
import io.github.intellij.dlanguage.DLanguage;
import io.github.intellij.dlanguage.features.formatter.DCodeStyle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.StringReader;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The code style of D, from the saved state to the formatted text.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class DCodeStyleTest {
    /**
     * As the versions before the properties have written it.
     */
    private static final String OLD_XML = """
        <value version="173">
          <DCodeStyleSettings>
            <option name="SPACE_BEFORE_IMPORT_BINDS_COLON" value="false" />
          </DCodeStyleSettings>
          <codeStyleSettings language="D">
            <option name="KEEP_LINE_BREAKS" value="false" />
            <indentOptions>
              <option name="INDENT_SIZE" value="2" />
            </indentOptions>
          </codeStyleSettings>
        </value>
        """;

    private static int ourFileCount;

    @Test
    public void oldSettingsAreRead() throws Exception {
        CodeStyleSettings settings = new CodeStyleSettings();
        settings.loadState(CodeStyleXml.readScheme(JDOMUtil.load(new StringReader(OLD_XML))));
        CodeStyleValues values = settings.getValues(DLanguage.INSTANCE);
        assertFalse(values.get(DCodeStyle.SPACE_BEFORE_IMPORT_BINDS_COLON));
        assertFalse(values.get(StandardCodeStyle.KEEP_LINE_BREAKS));
        assertEquals(2, values.get(StandardCodeStyle.INDENT_SIZE));

        CodeStyleSchemeState state = settings.getState();
        assertNull(state.xml, "nothing is left as xml");
        CodeStyleSettings again = new CodeStyleSettings();
        again.loadState(state);
        assertEquals(settings, again);
    }

    @Test
    public void nothingIsWrittenForDefaults() {
        CodeStyleSchemeState state = new CodeStyleSettings().getState();
        assertNull(state.getGroup("DCodeStyleSettings"));
        assertNull(state.getLanguage("D"));
    }

    @Test
    public void defaultsOfTheLanguage() {
        CommonCodeStyleSettings settings = new CodeStyleSettings().getCommonSettings(DLanguage.INSTANCE);
        CommonCodeStyleSettings.IndentOptions indents = Objects.requireNonNull(settings.getIndentOptions());
        assertEquals(4, indents.INDENT_SIZE);
        assertEquals(4, indents.CONTINUATION_INDENT_SIZE);
        assertFalse(settings.LINE_COMMENT_AT_FIRST_COLUMN);
        assertFalse(settings.BLOCK_COMMENT_AT_FIRST_COLUMN);
    }

    @Test
    public void spaceBeforeImportColon(CodeInsightTestFixture fixture) throws Exception {
        checkOption(
            fixture,
            DCodeStyle.SPACE_BEFORE_IMPORT_BINDS_COLON,
            false,
            "import std.stdio : stderr, writeln;",
            "import std.stdio: stderr, writeln;"
        );
    }

    @Test
    public void indentSize(CodeInsightTestFixture fixture) throws Exception {
        checkOption(
            fixture,
            StandardCodeStyle.INDENT_SIZE,
            2,
            "void main() {\n    foo();\n    bar();\n}",
            "void main() {\n  foo();\n  bar();\n}"
        );
    }

    private static <T> void checkOption(
        CodeInsightTestFixture fixture,
        CodeStyleProperty<T> property,
        T value,
        String before,
        String after
    ) throws Exception {
        CodeStyleSettings settings = new CodeStyleSettings();
        assertEquals(before, format(fixture, before, settings), "with the defaults");

        assertTrue(isOnPage(property), "on a page");
        settings.getValues(DLanguage.INSTANCE).set(property, value);
        assertEquals(after, format(fixture, before, settings));
    }

    private static boolean isOnPage(CodeStyleProperty<?> property) {
        CodeStyleDescription description = CodeStyleDescription.forLanguage(DLanguage.INSTANCE);
        assertNotNull(description);
        return description.getPages().stream()
            .flatMap(page -> page.getSections().stream())
            .flatMap(section -> section.getRows().stream())
            .anyMatch(row -> row.property() == property);
    }

    private static String format(CodeInsightTestFixture fixture, String text, CodeStyleSettings settings) throws Exception {
        Project project = fixture.getProject();
        PsiFile file = fixture.addFileToProject(CodeInsightTestFixture.SOURCE_ROOT + "/f" + ourFileCount++ + "/dune.d", text);
        CodeStyleSettingsManager manager = CodeStyleSettingsManager.getInstance(project);
        manager.setTemporarySettings(settings);
        try {
            WriteAction.run(() -> project.getApplication()
                .getInstance(TransferredWriteActionService.class)
                .runOnEdtWithTransferredWriteActionAndWait(() -> CommandProcessor.getInstance().newCommand().project(project)
                    .run(() -> CodeStyleManager.getInstance(project).reformatText(file, 0, file.getTextLength()))));
        }
        finally {
            manager.dropTemporarySettings();
        }
        return ReadAction.compute(() -> PsiDocumentManager.getInstance(project).getDocument(file).getText());
    }
}
