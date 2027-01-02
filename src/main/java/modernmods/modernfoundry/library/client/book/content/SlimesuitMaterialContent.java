package modernmods.modernfoundry.library.client.book.content;

import modernmods.hilt.client.book.data.BookData;
import modernmods.hilt.util.html.HtmlSerializable;
import modernmods.modernfoundry.TConstruct;
import modernmods.modernfoundry.library.materials.definition.MaterialId;
import modernmods.modernfoundry.library.materials.definition.MaterialVariantId;
import modernmods.modernfoundry.library.materials.stats.MaterialStatsId;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public final class SlimesuitMaterialContent extends AbstractMaterialContent {
  private final MaterialStatsId stat;
  private final String group;

  public SlimesuitMaterialContent(MaterialVariantId material, boolean detailed, String group, MaterialStatsId stat) {
    super(material, detailed);
    this.stat = stat;
    this.group = group;
  }

  @Override public ResourceLocation getId() { return TConstruct.getResource(group + "_material"); }
  @Override @Nullable protected MaterialStatsId getStatType(int index) { return index == 0 ? stat : null; }
  @Override protected String getTextKey(MaterialId material) { return materialText(material, group); }
  @Override protected boolean supportsStatType(MaterialStatsId type) { return stat.equals(type); }
  @Override protected HtmlSerializable makeStatsHtml(BookData data) { return makeStatHtml(stat, true, !group.equals("slime")); }
}
