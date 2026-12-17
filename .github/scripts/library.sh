#!/usr/bin/env bash
source .github/scripts/common.sh
PKG=ua.pkng.library
adb install -r library/app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n $PKG/.LoginActivity
shot 01_login 6
# невірний пароль
type_into editLogin admin; type_into editPassword wrong; hide_kb
tap_id btnLogin; shot 02_wrong_password 3
# вхід адміністратора
type_into editPassword admin123; hide_kb
tap_id btnLogin; shot 03_books_admin 4
# автори: додати нового автора
tap_id btnAuthors; shot 04_authors 3
type_into editAuthor "Taras%sShevchenko"; hide_kb
tap_id btnSaveAuthor; shot 05_author_added 3
# спроба видалити автора, у якого є книги
tap_text "Іван Франко"; tap_id btnDeleteAuthor; shot 06_delete_author_error 3
back
# додати книгу
tap_id btnAddBook; sleep 2
type_into editTitle Kobzar; type_into editYear 1840; hide_kb
tap_id spinnerAuthor; sleep 1; tap_text "Taras Shevchenko"; sleep 1
shot 07_new_book_form 1
tap_id btnSave; shot 08_book_added 3
# змінити рік книги
tap_text "Kobzar"; sleep 2
type_into editYear 1860; hide_kb
shot 09_edit_form 1
tap_id btnSave; shot 10_book_updated 3
# видалити книгу
tap_text "Kobzar"; sleep 2
tap_id btnDelete; shot 11_book_deleted 3
# видалити нового автора (книг у нього вже немає)
tap_id btnAuthors; sleep 2
tap_text "Taras Shevchenko"; tap_id btnDeleteAuthor; shot 12_author_deleted 3
back
# вихід і вхід читачем: змінювати дані не можна
tap_id btnLogout; sleep 3
type_into editLogin reader; type_into editPassword reader123; hide_kb
tap_id btnLogin; shot 13_books_reader 4
tap_text "Місто"; sleep 2
tap_id btnSave; shot 14_reader_forbidden 3
exit 0
