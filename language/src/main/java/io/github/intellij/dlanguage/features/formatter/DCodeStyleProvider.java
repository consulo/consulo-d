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
package io.github.intellij.dlanguage.features.formatter;

import consulo.annotation.component.ExtensionImpl;
import consulo.d.localize.DLocalize;
import consulo.language.Language;
import consulo.language.codeStyle.property.CodeStyleDescription;
import consulo.language.codeStyle.property.CodeStylePage;
import consulo.language.codeStyle.property.LanguageCodeStyleProvider;
import consulo.language.codeStyle.property.StandardCodeStyle;
import consulo.language.codeStyle.property.StandardCodeStylePages;
import consulo.language.codeStyle.property.StandardIndents;
import io.github.intellij.dlanguage.DLanguage;
import io.github.intellij.dlanguage.DlangFileType;

@ExtensionImpl
public class DCodeStyleProvider implements LanguageCodeStyleProvider {
    @Override
    public Language getLanguage() {
        return DLanguage.INSTANCE;
    }

    @Override
    public void describe(CodeStyleDescription description) {
        description.group(DCodeStyle.GROUP);
        description.defaults()
            .set(StandardCodeStyle.CONTINUATION_INDENT_SIZE, 4)
            .set(StandardCodeStyle.LINE_COMMENT_AT_FIRST_COLUMN, false)
            .set(StandardCodeStyle.BLOCK_COMMENT_AT_FIRST_COLUMN, false);

        description.indents(StandardIndents.SMART);

        description.page(StandardCodeStylePages.SPACES)
            .add(DCodeStyle.SPACE_BEFORE_IMPORT_BINDS_COLON);

        description.page(StandardCodeStylePages.BLANK_LINES)
            .add(StandardCodeStyle.KEEP_BLANK_LINES_IN_CODE);

        description.page(StandardCodeStylePages.WRAPPING)
            .add(
                StandardCodeStyle.RIGHT_MARGIN,
                StandardCodeStyle.WRAP_ON_TYPING,
                StandardCodeStyle.WRAP_LONG_LINES,
                StandardCodeStyle.KEEP_LINE_BREAKS
            );

        for (CodeStylePage page : description.getPages()) {
            page.sample(DLocalize.codestyleSample(), DlangFileType.INSTANCE);
        }

        description.page(StandardCodeStylePages.CODE_GENERATION)
            .add(
                StandardCodeStyle.LINE_COMMENT_AT_FIRST_COLUMN,
                StandardCodeStyle.LINE_COMMENT_ADD_SPACE,
                StandardCodeStyle.BLOCK_COMMENT_AT_FIRST_COLUMN
            );
    }
}
