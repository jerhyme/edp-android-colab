package com.example.myapplication

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
fun DishListScreen(
    viewModel: DishViewModel,
    onDishClick: (Int) -> Unit
) {

    val dishes by viewModel.dishes.collectAsStateWithLifecycle()

    var newDishName by remember {
        mutableStateOf("")
    }

    var dishBeingEdited by remember {
        mutableStateOf<Dish?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "My Dishes",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // CREATE
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedTextField(
                value = newDishName,
                onValueChange = {
                    newDishName = it
                },
                label = {
                    Text("New dish name")
                },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Button(
                onClick = {
                    viewModel.addDish(newDishName)
                    newDishName = ""
                }
            ) {
                Text("Add")
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // READ
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            items(
                items = dishes,
                key = { it.id }
            ) { dish ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDishClick(dish.id)
                        }
                ) {

                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = dish.name,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "${dish.recipes.size} step(s)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // EDIT
                        TextButton(
                            onClick = {
                                dishBeingEdited = dish
                            }
                        ) {
                            Text("Edit")
                        }

                        // DELETE - TODO 7
                        TextButton(
                            onClick = {
                                viewModel.deleteDish(dish.id)
                            }
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }

    // UPDATE - TODO 8
    val editing = dishBeingEdited

    if (editing != null) {

        EditDialog(
            title = "Rename dish",
            initialText = editing.name,

            onConfirm = { newName ->

                viewModel.updateDish(
                    editing.id,
                    newName
                )

                dishBeingEdited = null
            },

            onDismiss = {
                dishBeingEdited = null
            }
        )
    }
}


// Reusable edit dialog
@Composable
fun EditDialog(
    title: String,
    initialText: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {

    var text by remember {
        mutableStateOf(initialText)
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(title)
        },

        text = {

            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                },
                singleLine = true
            )
        },

        confirmButton = {

            TextButton(
                onClick = {
                    onConfirm(text)
                }
            ) {
                Text("Save")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}