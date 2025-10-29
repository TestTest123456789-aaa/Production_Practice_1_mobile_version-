<?php
header("Content-Type: application/json");

$mysqli = new mysqli('192.168.0.79', 'root', '', 'singin');
if ($mysqli->connect_error) {
    echo json_encode(['error' => 'Ошибка подключения к БД']);
    exit;
}

$mysqli->set_charset("utf8");

$zakazchik       = $mysqli->real_escape_string($_GET['zakazchik'] ?? '');
$tip_Ekskursi    = $mysqli->real_escape_string($_GET['tip_Ekskursi'] ?? '');
$kolvo_lydey     = $mysqli->real_escape_string($_GET['kolvo_lydey'] ?? '');
$contact_Phone   = $mysqli->real_escape_string($_GET['contact_Phone'] ?? '');
$data_Ispolnenia = $mysqli->real_escape_string($_GET['data_Ispolnenia'] ?? '');
$vremya_ekskursii= $mysqli->real_escape_string($_GET['vremya_ekskursii'] ?? '');
$contact_Email   = $mysqli->real_escape_string($_GET['contact_Email'] ?? '');
$userId          = $mysqli->real_escape_string($_GET['userId'] ?? '');

$dataSozdania = date("Y-m-d H:i:s");

$query_zayavka = $mysqli->query("
    INSERT INTO `zayavki` (
        `zakazchik`, `tip_Ekskursi`, `kolvo_lydey`, 
        `contact_Phone`, `data_Ispolnenia`, `vremya_ekskursii`, `contact_Email`,
        `data_Sozdania_Zayavki`, `status`, `userId`
    ) VALUES (
        '$zakazchik', '$tip_Ekskursi', '$kolvo_lydey',
        '$contact_Phone', '$data_Ispolnenia', '$vremya_ekskursii', '$contact_Email',
        '$dataSozdania', 'На рассмотрении', '$userId'
    )
");

if ($query_zayavka) {
    echo "1";
} else {
    echo json_encode(['error' => 'Ошибка SQL: ' . $mysqli->error]);
}
?>