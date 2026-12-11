@file:OptIn(org.jetbrains.compose.resources.InternalResourceApi::class)

package malutibus.composeapp.generated.resources

import kotlin.OptIn
import kotlin.String
import kotlin.collections.MutableMap
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.StringResource

private object CommonMainString0 {
  public val action_mark_arrived: StringResource by 
      lazy { init_action_mark_arrived() }

  public val app_name: StringResource by 
      lazy { init_app_name() }

  public val sign_out: StringResource by 
      lazy { init_sign_out() }
}

@InternalResourceApi
internal fun _collectCommonMainString0Resources(map: MutableMap<String, StringResource>) {
  map.put("action_mark_arrived", CommonMainString0.action_mark_arrived)
  map.put("app_name", CommonMainString0.app_name)
  map.put("sign_out", CommonMainString0.sign_out)
}

internal val Res.string.action_mark_arrived: StringResource
  get() = CommonMainString0.action_mark_arrived

private fun init_action_mark_arrived(): StringResource =
    org.jetbrains.compose.resources.StringResource(
  "string:action_mark_arrived", "action_mark_arrived",
    setOf(
      org.jetbrains.compose.resources.ResourceItem(setOf(),
    "composeResources/malutibus.composeapp.generated.resources/values/strings.commonMain.cvr", 10,
    43),
    )
)

internal val Res.string.app_name: StringResource
  get() = CommonMainString0.app_name

private fun init_app_name(): StringResource = org.jetbrains.compose.resources.StringResource(
  "string:app_name", "app_name",
    setOf(
      org.jetbrains.compose.resources.ResourceItem(setOf(),
    "composeResources/malutibus.composeapp.generated.resources/values/strings.commonMain.cvr", 54,
    32),
    )
)

internal val Res.string.sign_out: StringResource
  get() = CommonMainString0.sign_out

private fun init_sign_out(): StringResource = org.jetbrains.compose.resources.StringResource(
  "string:sign_out", "sign_out",
    setOf(
      org.jetbrains.compose.resources.ResourceItem(setOf(),
    "composeResources/malutibus.composeapp.generated.resources/values/strings.commonMain.cvr", 87,
    28),
    )
)
