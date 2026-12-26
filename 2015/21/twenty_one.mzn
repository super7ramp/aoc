% helpers
function var int: ceil_div(int: a, var int: b) = (a + b - 1) div b;
enum stats = { cost, damage, defense };

% params
array[1..5, stats] of int: weapons =
  [|  8, 4, 0 % dagger
   | 10, 5, 0 % shortsword
   | 25, 6, 0 % warhammer
   | 40, 7, 0 % longsword
   | 74, 8, 0 % greataxe
   |];
array[1..5, stats] of int: armors =
  [|  13, 0, 1 % leather
   |  31, 0, 2 % chainmail
   |  53, 0, 3 % splintmail
   |  75, 0, 4 % bandedmail
   | 102, 0, 5 % platemail
   |];
array[1..6, stats] of int: rings =
  [|  25, 1, 0 % damage +1
   |  50, 2, 0 % damage +2
   | 100, 3, 0 % damage +3
   |  20, 0, 1 % defense +1
   |  40, 0, 2 % defense +2
   |  80, 0, 3 % defense +3
   |];
int: player_hit = 100;
int: boss_hit;
int: boss_damage;
int: boss_defense;
{1..2}: part;

% variables
var {1..5}: selected_weapon;
var set of {1..5}: selected_armor;
var set of {1..6}: selected_rings;
var int: player_damage = weapons[selected_weapon, damage]
  + sum(ring in selected_rings)(rings[ring, damage]);
var int: player_defense =
  sum(armor in selected_armor)(armors[armor, defense])
  + sum(ring in selected_rings)(rings[ring, defense]);
var int: player_cost =
  weapons[selected_weapon, cost]
  + sum(armor in selected_armor)(armors[armor, cost])
  + sum(ring in selected_rings)(rings[ring, cost]);
%
% Each round: 
%   boss_hit -= max(player_damage - boss_defense, 1)
%   player_hit -= max(boss_damage - player_defense, 1)
%
% At round n:
%   boss_hit[n] = boss_hit[0] - n*max(player_damage - boss_defense, 1)
%   player_hit[n] = player_hit[0] - n*max(boss_damage - player_defense, 1)
%
% At the end:
%   boss_hit[n1] <= 0 <=> boss_hit[0] - n1*max(player_damage - boss_defense, 1) <= 0
%                     <=> n1 >= boss_hit[0]/max(player_damage-boss_defense, 1)
%
% player_hit[n2] <= 0 <=> player_hit[0] - n2*max(boss_damage - player_defense, 1) <= 0
%                     <=> n2 >= player_hit[0]/max(boss_damage-player_defense, 1)
%
% We want n2 >= n1 (boss must die before player; not strict >, because player starts first)
%
% Hence player_hit[0]/max(boss_damage-player_defense, 1) >= boss_hit[0]/max(player_damage-boss_defense, 1)
% which gives:
%
var bool: player_wins = ceil_div(player_hit, max(boss_damage - player_defense, 1)) >= ceil_div(boss_hit, max(player_damage - boss_defense, 1));
var int: objective = if part == 1 then player_cost else -player_cost endif;

% constraints
constraint card(selected_armor) <= 1;
constraint card(selected_rings) <= 2;
constraint player_wins == (part == 1);

% go!
solve minimize objective;
output show(player_cost);
