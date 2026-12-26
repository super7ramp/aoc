include "partition_set.mzn";

% params
%% weights, e.g. {1,2,3,4,5,7,8,9,10,11};
set of int: weights;
%% group_count: 3 for part 1, 4 for part 2
int: group_count;

% variables
array[1..group_count] of var set of weights: groups;
var int: group1_size = card(groups[1]);
%% using log_qe intead of qe because qe overflows
var float: group1_log_qe = sum(weight in groups[1])(ln(int2float(weight)));

% constraints
constraint partition_set(groups, weights);
constraint forall(group in groups)(card(group) > 0);
constraint forall(group in groups[2..group_count])(
  sum(weight in groups[1])(weight) == sum(weight in group)(weight));

% go!
% Solver configuration: Either "COIN-BC" or "HiGHS" or "OR Tools CP-SAT"; "Geocode" struggles, other ones fail
solve minimize group1_size*1000+group1_log_qe;
output ["groups", show(groups), "\n",
        "group 1 qe: ", show(product(weight in groups[1])(weight))];
