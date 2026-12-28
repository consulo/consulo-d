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

import consulo.d.localize.DLocalize;
import consulo.language.codeStyle.localize.CodeStyleLocalize;
import consulo.language.codeStyle.property.CodeStyleProperty;
import consulo.language.codeStyle.property.CodeStylePropertyGroup;

public final class DCodeStyle {
    public static final CodeStylePropertyGroup GROUP = CodeStylePropertyGroup.create("DCodeStyleSettings");

    public static final CodeStyleProperty<Boolean> SPACE_BEFORE_IMPORT_BINDS_COLON = GROUP.bool("SPACE_BEFORE_IMPORT_BINDS_COLON")
        .title(DLocalize.codeStyleSpaceBeforeImportColon())
        .section(CodeStyleLocalize.groupSpacesOther())
        .defaultValue(true)
        .build();

    private DCodeStyle() {
    }
}
