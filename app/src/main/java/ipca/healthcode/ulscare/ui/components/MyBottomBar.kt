package ipca.healthcode.ulscare.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Screen
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

data class BottomBarItem(
    val icon : Int,
    val label : String,
    val route : String
)

@Composable
fun MyBottomBar (
    navController: NavController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Os mesmos quatro separadores dos mockups: Início, Caixas, Cuidados e Aprender.
    val items = listOf(
        BottomBarItem(
            icon = R.drawable.ic_home,
            label = "Início",
            route = Screen.Home.route
        ),
        BottomBarItem(
            icon = R.drawable.ic_medication,
            label = "Caixas",
            route = Screen.Medications.route
        ),
        BottomBarItem(
            icon = R.drawable.ic_care,
            label = "Cuidados",
            route = Screen.Care.route
        ),
        BottomBarItem(
            icon = R.drawable.ic_learn,
            label = "Aprender",
            route = Screen.Learn.route
        )
    )

    NavigationBar() {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        launchSingleTop = true
                        popUpTo(Screen.Home.route)
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = item.label,
                        modifier = Modifier.size(26.dp)
                    )
                },
                label = { Text(item.label) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyBottomBarPreview() {
    ULSCareTheme {
        MyBottomBar()
    }
}
