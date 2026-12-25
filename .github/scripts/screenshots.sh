#!/usr/bin/env bash
source "$(dirname "$0")/lib.sh"

launch
sleep 20
shot automatic "Playing in"
tap "436p, 1.5 Mbps"
sleep 12
shot quality "x 436"
