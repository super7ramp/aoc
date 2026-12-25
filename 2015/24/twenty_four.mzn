include "partition_set.mzn";

% params
%set of int: weights = {1,2,3,4,5,7,8,9,10,11};
set of int: weights;

% variables
var set of weights: group1;
var set of weights: group2;
var set of weights: group3;
var set of weights: group4;
var int: group1_size = card(group1);
var float: group1_log_qe = sum(weight in group1)(ln(int2float(weight)));

% constraints
%% packages are split between groups; no empty group
constraint partition_set([group1, group2, group3, group4], weights);
constraint card(group1) > 0;
constraint card(group2) > 0;
constraint card(group3) > 0;
constraint card(group4) > 0;
%% the groups must have the same weight
constraint sum(weight in group1)(weight) == sum(weight in group2)(weight);
constraint sum(weight in group1)(weight) == sum(weight in group3)(weight);
constraint sum(weight in group1)(weight) == sum(weight in group4)(weight);

% go! (with or-tools)
solve minimize group1_size*1000+group1_log_qe;
output ["group 1: ", show(group1), "\n",
        "group 2: ", show(group2), "\n",
        "group 3: ", show(group3), "\n",
        "group 4: ", show(group4), "\n",
        "group 1 qe: ", show(product(weight in group1)(weight))];
