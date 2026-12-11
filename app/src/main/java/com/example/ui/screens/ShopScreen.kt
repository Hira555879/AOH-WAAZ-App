package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CustomShopEntity
import com.example.data.CustomShopItemEntity
import com.example.data.OrderFulfillmentType
import com.example.data.ShopCategory
import com.example.ui.AwaazUiState
import com.example.ui.components.NotebookLedgerBox
import com.example.ui.components.formatRelativeTime
import com.example.ui.effects.AwaazGlowButton
import com.example.ui.effects.AwaazGlowSurface
import com.example.ui.theme.LocalAwaazPalette

@Composable
fun ShopScreen(
  uiState: AwaazUiState,
  onSaveShopAndOptionalItem: (
    existingShopId: String?,
    shopName: String,
    category: ShopCategory,
    locationNote: String,
    itemName: String,
    itemDescription: String,
    priceText: String,
    currency: String,
  ) -> Boolean,
  onSaveShopItem: (
    existingItemId: String?,
    shopId: String,
    itemName: String,
    description: String,
    priceText: String,
    currency: String,
  ) -> Boolean,
  onDeleteShop: (String) -> Unit,
  onDeleteShopItem: (String) -> Unit,
  onSelectFulfillmentType: (OrderFulfillmentType) -> Unit,
  onAddToCart: (CustomShopItemEntity) -> Unit,
  onDecrementCartItem: (String) -> Unit,
  onPlaceOrder: (fulfillmentType: OrderFulfillmentType, deliveryLocation: String) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(ShopCategory.ALL) }
  var deliverySpot by remember { mutableStateOf("Main Student Plaza") }

  var showAddShopSheet by remember { mutableStateOf(false) }
  var editingShop by remember { mutableStateOf<CustomShopEntity?>(null) }

  var itemSheetShop by remember { mutableStateOf<CustomShopEntity?>(null) }
  var editingItem by remember { mutableStateOf<CustomShopItemEntity?>(null) }

  val filteredShops = remember(uiState.shopsWithItems, searchQuery, selectedCategory) {
    val q = searchQuery.trim().lowercase()
    uiState.shopsWithItems.filter { entry ->
      val catMatch = selectedCategory == ShopCategory.ALL || entry.shop.category == selectedCategory.name
      val queryMatch = q.isEmpty() ||
        entry.shop.name.lowercase().contains(q) ||
        entry.shop.locationNote.lowercase().contains(q) ||
        entry.items.any { it.name.lowercase().contains(q) || it.description.lowercase().contains(q) }
      catMatch && queryMatch
    }
  }

  val fulfillmentType = uiState.selectedFulfillmentType

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Header + Add Shop Button
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = "Shop Directory",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
          )
          Text(
            text = "Add shop names, items, and prices yourself whenever needed.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        AwaazGlowButton(
          onClick = {
            editingShop = null
            showAddShopSheet = true
          },
          colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
          modifier = Modifier
            .height(44.dp)
            .testTag("shop_add_new_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Add Shop", color = Color.White, style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    // Empty State when no shops exist yet
    if (uiState.shopsWithItems.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_empty_state"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(palette.softTint),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.AddBusiness,
                contentDescription = "Empty shop directory",
                tint = palette.primary,
                modifier = Modifier.size(32.dp),
              )
            }
            Text(
              text = "Shop Section is Empty",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = palette.textPrimary,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "No shops or prices are pre-filled. Tap below to add your own shop names, items, and prices anytime based on your situation.",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            AwaazGlowButton(
              onClick = {
                editingShop = null
                showAddShopSheet = true
              },
              colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("shop_empty_add_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Add Shop, Item & Price", color = Color.White, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    } else {
      // Search & Category Filters (only shown once user has added shops)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search your shops or items…") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search shops") },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(Icons.Filled.Close, contentDescription = "Clear search")
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = palette.primary,
              unfocusedBorderColor = palette.border,
              focusedContainerColor = palette.card,
              unfocusedContainerColor = palette.card,
            ),
            modifier = Modifier.fillMaxWidth(),
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ShopCategory.entries) { category ->
              val selected = category == selectedCategory
              AwaazGlowSurface(
                onClick = { selectedCategory = category },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) palette.primary else palette.card,
                border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
              ) {
                Text(
                  text = category.label,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = if (selected) Color.White else palette.textPrimary,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
              }
            }
          }
        }
      }

      if (filteredShops.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "No matching shops or items found for your filter.",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      } else {
        items(filteredShops, key = { it.shop.id }) { entry ->
          val shop = entry.shop
          val categoryEnum = runCatching { ShopCategory.valueOf(shop.category) }.getOrDefault(ShopCategory.GENERAL)
          NotebookLedgerBox(
            title = shop.name,
            subtitle = buildString {
              append(categoryEnum.label)
              if (shop.locationNote.isNotBlank()) append(" · ${shop.locationNote}")
              append(" · ${entry.items.size} items")
            },
            modifier = Modifier.testTag("shop_card_${shop.id}"),
            trailing = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                AwaazGlowSurface(
                  onClick = {
                    editingItem = null
                    itemSheetShop = shop
                  },
                  shape = RoundedCornerShape(10.dp),
                  color = palette.primary,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add item", tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("Item", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                  }
                }
                IconButton(
                  onClick = {
                    editingShop = shop
                    showAddShopSheet = true
                  },
                  modifier = Modifier.size(34.dp),
                ) {
                  Icon(Icons.Filled.Edit, contentDescription = "Edit shop", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                }
                IconButton(
                  onClick = { onDeleteShop(shop.id) },
                  modifier = Modifier.size(34.dp),
                ) {
                  Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete shop", tint = palette.liveRed, modifier = Modifier.size(17.dp))
                }
              }
            },
          ) {
            if (entry.items.isEmpty()) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    editingItem = null
                    itemSheetShop = shop
                  }
                  .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "No items added to this shop yet. Tap '+ Item' to add products & prices.",
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                  modifier = Modifier.weight(1f),
                )
              }
            } else {
              entry.items.forEachIndexed { idx, item ->
                val qty = uiState.cartEntries.firstOrNull { it.item.id == item.id }?.quantity ?: 0
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = item.name,
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                      color = palette.textPrimary,
                    )
                    if (item.description.isNotBlank()) {
                      Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Text(
                      text = item.priceLabel,
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                      color = palette.primarySoft,
                    )
                  }

                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                      onClick = {
                        editingItem = item
                        itemSheetShop = shop
                      },
                      modifier = Modifier.size(32.dp),
                    ) {
                      Icon(Icons.Filled.Edit, contentDescription = "Edit item", tint = palette.textSecondary, modifier = Modifier.size(15.dp))
                    }
                    IconButton(
                      onClick = { onDeleteShopItem(item.id) },
                      modifier = Modifier.size(32.dp),
                    ) {
                      Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete item", tint = palette.liveRed, modifier = Modifier.size(16.dp))
                    }

                    if (qty == 0) {
                      AwaazGlowButton(
                        onClick = { onAddToCart(item) },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                        modifier = Modifier
                          .height(38.dp)
                          .testTag("add_item_${item.id}"),
                      ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add ${item.name}", tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Add", color = Color.White, style = MaterialTheme.typography.labelSmall)
                      }
                    } else {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                      ) {
                        AwaazGlowSurface(
                          onClick = { onDecrementCartItem(item.id) },
                          shape = CircleShape,
                          color = palette.pill,
                          border = BorderStroke(1.dp, palette.border),
                          modifier = Modifier.size(32.dp),
                        ) {
                          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = palette.textPrimary, modifier = Modifier.size(14.dp))
                          }
                        }
                        Text(
                          text = qty.toString(),
                          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                          color = palette.textPrimary,
                        )
                        AwaazGlowSurface(
                          onClick = { onAddToCart(item) },
                          shape = CircleShape,
                          color = palette.primary,
                          modifier = Modifier.size(32.dp),
                        ) {
                          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = Color.White, modifier = Modifier.size(14.dp))
                          }
                        }
                      }
                    }
                  }
                }
                if (idx < entry.items.lastIndex) {
                  HorizontalDivider(color = palette.border)
                }
              }
            }
          }
        }
      }

      // Cart & Order Checkout Box (shown when user adds items to cart)
      if (uiState.cartEntries.isNotEmpty()) {
        item {
          val cartShop = uiState.shopsWithItems.firstOrNull { it.shop.id == uiState.cartEntries.first().item.shopId }?.shop
          NotebookLedgerBox(
            title = "Your Order (${cartShop?.name ?: "Selected Shop"})",
            subtitle = "Choose pickup or delivery to confirm your order",
            modifier = Modifier.testTag("shop_fulfillment_box"),
          ) {
            val pickupSelected = fulfillmentType == OrderFulfillmentType.PICKUP
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(if (pickupSelected) palette.softTint.copy(alpha = 0.55f) else Color.Transparent)
                .clickable { onSelectFulfillmentType(OrderFulfillmentType.PICKUP) }
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = if (pickupSelected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (pickupSelected) palette.primary else palette.textSecondary,
              )
              Icon(Icons.Filled.Storefront, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("Pick Up at Shop", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text("Collect from ${cartShop?.name ?: "shop"} directly", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              }
            }
            HorizontalDivider(color = palette.border)

            val deliverySelected = fulfillmentType == OrderFulfillmentType.DELIVERY
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(if (deliverySelected) palette.softTint.copy(alpha = 0.55f) else Color.Transparent)
                .clickable { onSelectFulfillmentType(OrderFulfillmentType.DELIVERY) }
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = if (deliverySelected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (deliverySelected) palette.primary else palette.textSecondary,
              )
              Icon(Icons.Filled.DeliveryDining, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("Shop Delivers Where You Are", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text("Delivered to your specified campus spot", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              }
            }
            HorizontalDivider(color = palette.chipOutline)

            if (fulfillmentType == OrderFulfillmentType.DELIVERY) {
              OutlinedTextField(
                value = deliverySpot,
                onValueChange = { deliverySpot = it },
                label = { Text("Delivery Spot") },
                leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = palette.primary,
                  unfocusedBorderColor = palette.border,
                ),
              )
              HorizontalDivider(color = palette.border)
            }

            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Order Total (${uiState.cartItemCount} items)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(uiState.cartTotalFormatted, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.primarySoft)
              }

              AwaazGlowButton(
                onClick = { onPlaceOrder(fulfillmentType, deliverySpot) },
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("shop_place_order_button"),
              ) {
                Text(
                  text = if (fulfillmentType == OrderFulfillmentType.PICKUP) {
                    "Confirm Pickup · ${uiState.cartTotalFormatted}"
                  } else {
                    "Confirm Delivery · ${uiState.cartTotalFormatted}"
                  },
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    }

    // Order History (if any orders were placed)
    if (uiState.orders.isNotEmpty()) {
      item {
        NotebookLedgerBox(
          title = "Your Orders (${uiState.orders.size})",
          subtitle = "Confirmed pickup and delivery history",
        ) {
          uiState.orders.forEachIndexed { index, order ->
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(order.shopName, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                Text(order.totalLabel, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = palette.primarySoft)
              }
              Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = palette.primary, modifier = Modifier.size(14.dp))
                Text(
                  text = "${order.status} · ${order.deliveryLocation} (${formatRelativeTime(order.createdAtMillis)})",
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.primarySoft,
                )
              }
            }
            if (index < uiState.orders.lastIndex) {
              HorizontalDivider(color = palette.border)
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(88.dp)) }
  }

  if (showAddShopSheet) {
    AddEditShopSheet(
      existingShop = editingShop,
      onDismiss = {
        showAddShopSheet = false
        editingShop = null
      },
      onSave = { shopName, category, locationNote, itemName, itemDescription, priceText, currency ->
        val ok = onSaveShopAndOptionalItem(
          editingShop?.id,
          shopName,
          category,
          locationNote,
          itemName,
          itemDescription,
          priceText,
          currency,
        )
        if (ok) {
          showAddShopSheet = false
          editingShop = null
        }
      },
    )
  }

  itemSheetShop?.let { targetShop ->
    AddEditShopItemSheet(
      shopName = targetShop.name,
      existingItem = editingItem,
      onDismiss = {
        itemSheetShop = null
        editingItem = null
      },
      onSave = { itemName, description, priceText, currency ->
        val ok = onSaveShopItem(
          editingItem?.id,
          targetShop.id,
          itemName,
          description,
          priceText,
          currency,
        )
        if (ok) {
          itemSheetShop = null
          editingItem = null
        }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddEditShopSheet(
  existingShop: CustomShopEntity?,
  onDismiss: () -> Unit,
  onSave: (
    shopName: String,
    category: ShopCategory,
    locationNote: String,
    itemName: String,
    itemDescription: String,
    priceText: String,
    currency: String,
  ) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var shopName by remember(existingShop) { mutableStateOf(existingShop?.name.orEmpty()) }
  var locationNote by remember(existingShop) { mutableStateOf(existingShop?.locationNote.orEmpty()) }
  var category by remember(existingShop) {
    mutableStateOf(
      existingShop?.category?.let { raw -> runCatching { ShopCategory.valueOf(raw) }.getOrNull() }
        ?: ShopCategory.GENERAL,
    )
  }

  var itemName by remember { mutableStateOf("") }
  var itemDescription by remember { mutableStateOf("") }
  var priceText by remember { mutableStateOf("") }
  var currency by remember { mutableStateOf("OMR") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.card,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (existingShop == null) "Add Shop, Item & Price" else "Edit Shop",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = palette.textPrimary,
        )
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textSecondary)
        }
      }

      OutlinedTextField(
        value = shopName,
        onValueChange = { shopName = it },
        label = { Text("Shop Name *") },
        placeholder = { Text("e.g., Campus Book & Coffee Corner") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("shop_name_input"),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = palette.primary,
          unfocusedBorderColor = palette.border,
        ),
      )

      OutlinedTextField(
        value = locationNote,
        onValueChange = { locationNote = it },
        label = { Text("Shop Location or Note (Optional)") },
        placeholder = { Text("e.g., Near Gate 2 or Counter B") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = palette.primary,
          unfocusedBorderColor = palette.border,
        ),
      )

      Text("Category", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ShopCategory.entries.filter { it != ShopCategory.ALL }.forEach { cat ->
          val selected = category == cat
          AwaazGlowSurface(
            onClick = { category = cat },
            shape = RoundedCornerShape(12.dp),
            color = if (selected) palette.primary else palette.pill,
            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
          ) {
            Text(
              text = cat.label,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = if (selected) Color.White else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            )
          }
        }
      }

      if (existingShop == null) {
        HorizontalDivider(color = palette.border)
        Text(
          text = "First Item & Price (Optional — you can also add items later)",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = palette.textPrimary,
        )

        OutlinedTextField(
          value = itemName,
          onValueChange = { itemName = it },
          label = { Text("Item / Service Name") },
          placeholder = { Text("e.g., Notebook Pack, Tea, Printout") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_first_item_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.border,
          ),
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = priceText,
            onValueChange = { input ->
              if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,3}$"))) {
                priceText = input
              }
            },
            label = { Text("Price") },
            placeholder = { Text("1.50") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1.3f)
              .testTag("shop_first_price_input"),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = palette.primary,
              unfocusedBorderColor = palette.border,
            ),
          )
          OutlinedTextField(
            value = currency,
            onValueChange = { if (it.length <= 5) currency = it.uppercase() },
            label = { Text("Currency") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(0.9f),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = palette.primary,
              unfocusedBorderColor = palette.border,
            ),
          )
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("OMR", "PKR", "USD", "AED", "SAR", "INR").forEach { code ->
            val selected = currency.equals(code, ignoreCase = true)
            AwaazGlowSurface(
              onClick = { currency = code },
              shape = RoundedCornerShape(10.dp),
              color = if (selected) palette.softTint else palette.pill,
              border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
            ) {
              Text(
                text = code,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) palette.primarySoft else palette.textSecondary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }

        OutlinedTextField(
          value = itemDescription,
          onValueChange = { itemDescription = it },
          label = { Text("Item Details (Optional)") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.border,
          ),
        )
      }

      AwaazGlowButton(
        onClick = {
          onSave(shopName, category, locationNote, itemName, itemDescription, priceText, currency)
        },
        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("shop_save_button"),
      ) {
        Text(
          text = if (existingShop == null) "Save Shop" else "Update Shop",
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddEditShopItemSheet(
  shopName: String,
  existingItem: CustomShopItemEntity?,
  onDismiss: () -> Unit,
  onSave: (
    itemName: String,
    description: String,
    priceText: String,
    currency: String,
  ) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var itemName by remember(existingItem) { mutableStateOf(existingItem?.name.orEmpty()) }
  var description by remember(existingItem) { mutableStateOf(existingItem?.description.orEmpty()) }
  var priceText by remember(existingItem) {
    mutableStateOf(existingItem?.priceAmount?.toString().orEmpty())
  }
  var currency by remember(existingItem) { mutableStateOf(existingItem?.currency ?: "OMR") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.card,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (existingItem == null) "Add Item to $shopName" else "Edit Item",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
          )
          Text(
            text = "Set item name, description, and price",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textSecondary)
        }
      }

      OutlinedTextField(
        value = itemName,
        onValueChange = { itemName = it },
        label = { Text("Item Name *") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = palette.primary,
          unfocusedBorderColor = palette.border,
        ),
      )

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = priceText,
          onValueChange = { input ->
            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,3}$"))) {
              priceText = input
            }
          },
          label = { Text("Price *") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1.3f),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.border,
          ),
        )
        OutlinedTextField(
          value = currency,
          onValueChange = { if (it.length <= 5) currency = it.uppercase() },
          label = { Text("Currency") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(0.9f),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.border,
          ),
        )
      }

      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("OMR", "PKR", "USD", "AED", "SAR", "INR").forEach { code ->
          val selected = currency.equals(code, ignoreCase = true)
          AwaazGlowSurface(
            onClick = { currency = code },
            shape = RoundedCornerShape(10.dp),
            color = if (selected) palette.softTint else palette.pill,
            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border),
          ) {
            Text(
              text = code,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (selected) palette.primarySoft else palette.textSecondary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }

      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text("Description (Optional)") },
        minLines = 2,
        maxLines = 3,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = palette.primary,
          unfocusedBorderColor = palette.border,
        ),
      )

      AwaazGlowButton(
        onClick = { onSave(itemName, description, priceText, currency) },
        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp),
      ) {
        Text(
          text = if (existingItem == null) "Add Item" else "Save Item",
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(modifier = Modifier.height(18.dp))
    }
  }
}
