<?php
	$mysqli = new mysqli('192.168.0.79', 'root', '', 'singin');
	$mysqli->query("SET NAMES UTF8");
	
	$fio = $_GET['fio'];
	$login = $_GET['login'];
	$password = $_GET['password'];
	
	// ищем пользователя
	$query_user = $mysqli->query("SELECT * FROM `users` WHERE `login`='".str_replace(' ', '', $login)."';");
	
	if($user_read = $query_user->fetch_row()) 
	{
		echo "0";
	} 
	else 
	{
	    // создаём пользователя
	    $query_user = $mysqli->query("INSERT INTO `users`(`fio`,`login`, `password`) VALUES ('".$fio."','".$login."','".$password."')");
	    echo "1";
	}

?>