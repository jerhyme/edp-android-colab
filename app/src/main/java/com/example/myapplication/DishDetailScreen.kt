package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DishDetailScreen(
    dishId: Int,
    viewModel: DishViewModel,
    onBack: () -> Unit
) {

    val dishes by viewModel.dishes.collectAsStateWithLifecycle()

    val dish = dishes.find {
        it.id == dishId
    }

    if (dish == null) {

        Text("Dish not found")

        return
    }

    var newStep by remember {
        mutableStateOf("")
    }

    var stepBeingEdited by remember {
        mutableStateOf<Recipe?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // BACK
        TextButton(
            onClick = onBack
        ) {
            Text("< Back")
        }

        // DISH NAME
        Text(
            text = dish.name,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Recipe steps",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // TODO 9 - CREATE
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedTextField(
                value = newStep,
                onValueChange = {
                    newStep = it
                },
                label = {
                    Text("New step")
                },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Button(
                onClick = {

                    viewModel.addRecipe(
                        dishId,
                        newStep
                    )

                    newStep = ""
                }
            ) {
                Text("Add")
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // TODO 10 - READ + DELETE
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            itemsIndexed(
                items = dish.recipes,
                key = { _, recipe ->
                    recipe.id
                }
            ) { index, recipe ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "${index + 1}. ${recipe.text}",
                        modifier = Modifier.weight(1f)
                    )

                    // EDIT
                    TextButton(
                        onClick = {
                            stepBeingEdited = recipe
                        }
                    ) {
                        Text("Edit")
                    }

                    // DELETE
                    TextButton(
                        onClick = {

                            viewModel.deleteRecipe(
                                dishId,
                                recipe.id
                            )
                        }
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }

    // TODO 11 - UPDATE
    val editing = stepBeingEdited

    if (editing != null) {

        EditDialog(
            title = "Edit recipe step",
            initialText = editing.text,

            onConfirm = { newText ->

                viewModel.updateRecipe(
                    dishId,
                    editing.id,
                    newText
                )

                stepBeingEdited = null
            },

            onDismiss = {
                stepBeingEdited = null
            }
        )
    }
}