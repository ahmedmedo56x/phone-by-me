package com.phoneby.me.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.navigation.NavController
import com.phoneby.me.data.PhoneRepository
import com.phoneby.me.ui.components.CenterColumn
import com.phoneby.me.ui.components.ThinTextField
import com.phoneby.me.ui.i18n.currentStrings

@Composable
fun ContactFormScreen(navController: NavController, contactId: String?) {
    val context = LocalContext.current
    val s = currentStrings()
    val existing = remember(contactId) {
        if (contactId == null) null else PhoneRepository.contacts().firstOrNull { it.id == contactId }
    }
    var firstName by remember { mutableStateOf(existing?.firstName.orEmpty()) }
    var lastName by remember { mutableStateOf(existing?.lastName.orEmpty()) }
    var company by remember { mutableStateOf(existing?.company.orEmpty()) }
    var address by remember { mutableStateOf(existing?.address.orEmpty()) }
    var birthday by remember { mutableStateOf(existing?.birthday.orEmpty()) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    val phones = remember { mutableStateListOf<String>().apply { addAll(existing?.phoneNumbers ?: listOf("")) } }
    val emails = remember { mutableStateListOf<String>().apply { addAll(existing?.emails ?: listOf("")) } }

    CenterColumn {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    s.cancel,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { navController.popBackStack() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
                Text(
                    if (contactId == null) s.newContact else s.editContact,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    s.done,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            val saved = PhoneRepository.saveContact(
                                contactId = contactId,
                                firstName = firstName,
                                lastName = lastName,
                                company = company,
                                phones = phones.filter { it.isNotBlank() },
                                emails = emails.filter { it.isNotBlank() },
                                address = address,
                                birthday = birthday,
                                notes = notes
                            )
                            Toast.makeText(
                                context,
                                if (saved != null) s.editLabels.saved else s.editLabels.saveFailed,
                                Toast.LENGTH_SHORT
                            ).show()
                            if (saved != null) navController.popBackStack()
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp)) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                }
                Text(
                    s.editLabels.addPhoto,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp)
                )
                Spacer(Modifier.height(12.dp))
                ThinTextField(firstName, s.editLabels.firstName, { firstName = it })
                ThinTextField(lastName, s.editLabels.lastName, { lastName = it })
                ThinTextField(company, s.editLabels.company, { company = it })

                phones.forEachIndexed { idx, value ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ThinTextField(
                            value = value,
                            label = "${s.editLabels.phone}${if (phones.size > 1) " ${idx + 1}" else ""}",
                            onValueChange = { phones[idx] = it },
                            keyboardType = KeyboardType.Phone
                        )
                        if (phones.size > 1) {
                            Text(
                                s.delete,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.clickable { phones.removeAt(idx) }.padding(end = 12.dp)
                            )
                        }
                    }
                }
                Text(
                    "+ ${s.editLabels.addPhone}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { phones.add("") }.padding(start = 16.dp, top = 4.dp)
                )

                emails.forEachIndexed { idx, value ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ThinTextField(
                            value = value,
                            label = "${s.editLabels.email}${if (emails.size > 1) " ${idx + 1}" else ""}",
                            onValueChange = { emails[idx] = it },
                            keyboardType = KeyboardType.Email
                        )
                        if (emails.size > 1) {
                            Text(
                                s.delete,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.clickable { emails.removeAt(idx) }.padding(end = 12.dp)
                            )
                        }
                    }
                }
                Text(
                    "+ ${s.editLabels.addEmail}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { emails.add("") }.padding(start = 16.dp, top = 4.dp)
                )

                ThinTextField(address, s.editLabels.fieldAddress, { address = it })
                ThinTextField(birthday, s.editLabels.fieldBirthday, { birthday = it })
                ThinTextField(notes, s.editLabels.fieldNotes, { notes = it }, singleLine = false)
            }
        }
    }
}
