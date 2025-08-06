package org.d3ifcool.medisgosh.ui.auth.terms_service

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ButtonDefaults.buttonElevation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsServiceScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    topPadding: Dp = 0.dp,
) {
    AppContainer.Default(
        modifier = modifier
    ) { innerPadding ->
        Spacer(Modifier.height(24.dp))

        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = AppDarkBlueColor
                    )
                }
                Text(
                    text = "Syarat & Ketentuan",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppDarkBlueColor
                )
                IconButton(
                    enabled = false,
                    onClick = { }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Transparent
                    )
                }
            }
            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                // Document Header
                Text(
                    text = "SURAT KEPUTUSAN (SK) MEDISGO",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Nomor: SK-MEDISGO/01-02/GABUNG/VII/2025",
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Tentang: Ketentuan Layanan Homecare bagi Tenaga Medis dan Pasien di Aplikasi MedisGo",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Dengan ini, MedisGo menetapkan ketentuan layanan yang berlaku bagi seluruh pihak yang menggunakan platform MedisGo, baik sebagai Tenaga Medis maupun Pasien, dalam rangka menjaga profesionalisme, kepercayaan, dan kualitas pelayanan homecare.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // BAB I - KETENTUAN UNTUK TENAGA MEDIS
                Text(
                    text = "BAB I - KETENTUAN UNTUK TENAGA MEDIS",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Pasal 1
                Text(
                    text = "Pasal 1 - Kewajiban Tenaga Medis",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column {
                    Text(
                        "1. Memberikan layanan sesuai jadwal yang telah dipesan oleh pasien.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "2. Menjaga etika dan profesionalisme dalam menjalankan tugas.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "3. Menjaga kerahasiaan data dan keluhan pasien.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pasal 2
                Text(
                    text = "Pasal 2 - Larangan Pembatalan Layanan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column {
                    Text(
                        "1. Tenaga Medis dilarang membatalkan layanan secara sepihak setelah pasien melakukan pembayaran, kecuali dalam keadaan darurat atau alasan medis yang dapat dibuktikan.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "2. Pelanggaran terhadap ketentuan ini akan dikenakan sanksi berupa:",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        Text("• Peringatan tertulis", fontSize = 14.sp, lineHeight = 20.sp)
                        Text(
                            "• Penangguhan akses ke platform",
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                        Text(
                            "• Pemutusan kerja sama secara permanen",
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pasal 3
                Text(
                    text = "Pasal 3 - Evaluasi Kinerja",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column {
                    Text(
                        "1. MedisGo akan melakukan evaluasi berkala terhadap kinerja Tenaga Medis.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "2. Komplain berulang dari pasien dapat dijadikan dasar penghentian kerja sama.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // BAB II - KETENTUAN UNTUK PASIEN
                Text(
                    text = "BAB II - KETENTUAN UNTUK PASIEN",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Pasal 4
                Text(
                    text = "Pasal 4 - Hak Pasien",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column {
                    Text(
                        "1. Memilih tenaga medis berdasarkan preferensi dan jadwal.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "2. Mendapatkan pelayanan yang sesuai dengan keluhan.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "3. Mengajukan penilaian atau komplain melalui aplikasi.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pasal 5
                Text(
                    text = "Pasal 5 - Kewajiban Pasien",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column {
                    Text(
                        "1. Mengisi data dengan jujur dan lengkap saat melakukan pemesanan.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "2. Berada di lokasi sesuai jadwal yang dipilih.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "3. Melakukan pembayaran penuh sebelum layanan dimulai.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "4. Bersikap sopan dan menghargai tenaga medis.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pasal 6
                Text(
                    text = "Pasal 6 - Ketentuan Pembatalan & Refund",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column {
                    Text(
                        "1. Pasien tidak dapat membatalkan layanan dan tidak berhak atas pengembalian dana setelah pembayaran dilakukan.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "2. Pasien wajib memastikan informasi yang diberikan sudah benar sebelum menyelesaikan transaksi.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "3. Jika ada kendala dari pihak tenaga medis, MedisGo akan membantu melakukan penjadwalan ulang atau penggantian tenaga medis tanpa refund.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // BAB III - PENUTUP
                Text(
                    text = "BAB III - PENUTUP",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Pasal 7
                Text(
                    text = "Pasal 7 - Persetujuan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Dengan mencentang \"Saya menyetujui ketentuan ini\", pengguna (Tenaga Medis maupun Pasien) menyatakan bahwa:",
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(modifier = Modifier.padding(start = 8.dp)) {
                    Text(
                        "• Telah membaca dan memahami isi Surat Keputusan ini.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "• Bersedia mengikuti seluruh peraturan yang ditetapkan oleh MedisGo.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Text(
                        "• Menyadari bahwa pelanggaran akan berdampak pada status keanggotaan atau akses terhadap layanan.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Footer
                Text(
                    text = "Ditetapkan di: Sukabumi",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Tanggal: 19 Juli 2025",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Manajemen MedisGo",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Tidak Setuju Button
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            navController.previousBackStackEntry?.savedStateHandle?.set("terms_accepted", false)
                            navController.popBackStack()
                        },
                        border = BorderStroke(width = 2.dp, color = Color.Red),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Tidak Setuju",
                            color = Color.Red,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }

                    // Setuju Button
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            navController.previousBackStackEntry?.savedStateHandle?.set("terms_accepted", true)
                            navController.popBackStack()
                        },
                        colors = buttonColors(containerColor = AppToscaColor),
                        shape = RoundedCornerShape(8.dp),
                        elevation = buttonElevation(defaultElevation = 5.dp)
                    ) {
                        Text(
                            text = "Setuju",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

}