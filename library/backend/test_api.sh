#!/usr/bin/env bash
# Перевірка REST API curl-запитами (виконується в CI перед запуском емулятора)
set -x
B=http://127.0.0.1:5000/api
curl -s -X POST $B/login -H 'Content-Type: application/json' -d '{"login":"admin","password":"wrong"}'; echo
TOKEN=$(curl -s -X POST $B/login -H 'Content-Type: application/json' -d '{"login":"admin","password":"admin123"}' | python3 -c 'import sys,json;print(json.load(sys.stdin)["token"])')
RTOKEN=$(curl -s -X POST $B/login -H 'Content-Type: application/json' -d '{"login":"reader","password":"reader123"}' | python3 -c 'import sys,json;print(json.load(sys.stdin)["token"])')
curl -s $B/books; echo
curl -s $B/books -H "Authorization: Bearer $TOKEN"; echo
curl -s -X POST $B/books -H "Authorization: Bearer $RTOKEN" -H 'Content-Type: application/json' -d '{"title":"Test","year":2000,"author_id":1}'; echo
curl -s $B/authors -H "Authorization: Bearer $TOKEN"; echo
