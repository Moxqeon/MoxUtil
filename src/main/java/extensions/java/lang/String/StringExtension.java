package extensions.java.lang.String;

import manifold.ext.rt.api.ExtensionSource;
import manifold.ext.rt.api.ExtensionSources;
import org.moxqeon.util.*;

@ExtensionSources({@ExtensionSource(source = StringUtil.class), @ExtensionSource(source = EncodeUtil.class), @ExtensionSource(source = DateFormatUtil.class), @ExtensionSource(source = HttpUtil.class), @ExtensionSource(source = SystemUtil.class)}) public final class StringExtension {
}
