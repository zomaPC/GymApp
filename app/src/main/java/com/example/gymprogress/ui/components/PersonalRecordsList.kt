package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gymprogress.domain.model.PersonalRecord

@Composable
fun PersonalRecordsList(
    personalRecords: List<PersonalRecord>,
    modifier: Modifier = Modifier
){
    LazyColumn(modifier = Modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
        ){
        items(personalRecords) { personalRecord ->

            ExerciseRecordCard(
                personalRecord = personalRecord,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}